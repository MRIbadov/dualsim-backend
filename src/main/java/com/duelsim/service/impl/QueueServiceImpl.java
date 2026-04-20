package com.duelsim.service.impl;

import com.duelsim.config.GameProperties;
import com.duelsim.config.RabbitMQConfig;
import com.duelsim.domain.entity.Match;
import com.duelsim.domain.entity.Player;
import com.duelsim.domain.entity.QueueEntry;
import com.duelsim.domain.enums.QueueStatus;
import com.duelsim.dto.request.JoinQueueRequest;
import com.duelsim.dto.response.QueueResponse;
import com.duelsim.event.MatchCreatedEvent;
import com.duelsim.exception.ConflictException;
import com.duelsim.exception.ResourceNotFoundException;
import com.duelsim.repository.MatchRepository;
import com.duelsim.repository.PlayerRepository;
import com.duelsim.repository.QueueEntryRepository;
import com.duelsim.service.MatchService;
import com.duelsim.service.QueueService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.lang.Nullable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class QueueServiceImpl implements QueueService {

    private static final Logger log = LoggerFactory.getLogger(QueueServiceImpl.class);

    private final QueueEntryRepository queueEntryRepository;
    private final PlayerRepository playerRepository;
    private final MatchRepository matchRepository;
    private final MatchService matchService;
    @Nullable
    private final RabbitTemplate rabbitTemplate;
    private final int ratingTolerance;

    public QueueServiceImpl(
            QueueEntryRepository queueEntryRepository,
            PlayerRepository playerRepository,
            MatchRepository matchRepository,
            MatchService matchService,
            @Nullable RabbitTemplate rabbitTemplate,
            GameProperties properties) {
        this.queueEntryRepository = queueEntryRepository;
        this.playerRepository = playerRepository;
        this.matchRepository = matchRepository;
        this.matchService = matchService;
        this.rabbitTemplate = rabbitTemplate;
        this.ratingTolerance = properties.getMatchmaking().getRatingTolerance();
    }

    @Override
    @Transactional
    public QueueResponse joinQueue(JoinQueueRequest request) {
        Player player = playerRepository.findByIdForUpdate(request.playerId())
            .orElseThrow(() -> new ResourceNotFoundException("Player not found: " + request.playerId()));

        if (queueEntryRepository.existsByPlayerIdAndStatus(player.getId(), QueueStatus.WAITING)) {
            throw new ConflictException("Player is already in the queue");
        }

        QueueEntry entry = new QueueEntry(player);
        QueueEntry saved = queueEntryRepository.save(entry);

        log.info("Player {} joined the queue (rating: {})", player.getUsername(), player.getRating());
        return QueueResponse.from(saved);
    }

    @Override
    @Scheduled(fixedDelayString = "${duelsim.matchmaking.interval-ms}")
    @Transactional
    public void processMatchmaking() {
        List<QueueEntry> waiting = queueEntryRepository.findByStatusOrderByJoinedAtAsc(QueueStatus.WAITING);

        if (waiting.size() < 2) {
            return;
        }

        List<QueueEntry> matched = new ArrayList<>();

        for (int i = 0; i < waiting.size(); i++) {
            QueueEntry entry1 = waiting.get(i);
            if (matched.contains(entry1)) continue;

            for (int j = i + 1; j < waiting.size(); j++) {
                QueueEntry entry2 = waiting.get(j);
                if (matched.contains(entry2)) continue;

                int ratingDiff = Math.abs(entry1.getRatingAtJoin() - entry2.getRatingAtJoin());
                if (ratingDiff <= ratingTolerance) {
                    createMatch(entry1, entry2);
                    matched.add(entry1);
                    matched.add(entry2);
                    break;
                }
            }
        }
    }

    private void createMatch(QueueEntry entry1, QueueEntry entry2) {
        entry1.markMatched();
        entry2.markMatched();
        queueEntryRepository.save(entry1);
        queueEntryRepository.save(entry2);

        Player p1 = entry1.getPlayer();
        Player p2 = entry2.getPlayer();

        Match match = new Match(p1, p2);
        Match saved = matchRepository.save(match);

        MatchCreatedEvent event = new MatchCreatedEvent(
            saved.getId(),
            p1.getId(),
            p2.getId(),
            p1.getRating(),
            p2.getRating()
        );

        if (rabbitTemplate != null) {
            rabbitTemplate.convertAndSend(
                RabbitMQConfig.MATCH_EXCHANGE,
                RabbitMQConfig.MATCH_ROUTING_KEY,
                event
            );
        } else {
            log.warn("RabbitMQ messaging is disabled; simulating match {} synchronously", saved.getId());
            matchService.simulateMatch(saved.getId());
        }

        log.info("Match created: {} vs {} (match ID: {})", p1.getUsername(), p2.getUsername(), saved.getId());
    }
}
