package com.duelsim.consumer;

import com.duelsim.config.RabbitMQConfig;
import com.duelsim.event.MatchCreatedEvent;
import com.duelsim.service.MatchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "duelsim.messaging.enabled", havingValue = "true", matchIfMissing = true)
public class MatchEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(MatchEventConsumer.class);

    private final MatchService matchService;

    public MatchEventConsumer(MatchService matchService) {
        this.matchService = matchService;
    }

    @RabbitListener(queues = RabbitMQConfig.MATCH_QUEUE)
    public void handleMatchCreated(MatchCreatedEvent event) {
        log.info("Received match event: {} (P1: {} [{}] vs P2: {} [{}])",
            event.matchId(), event.player1Id(), event.player1Rating(),
            event.player2Id(), event.player2Rating());

        try {
            matchService.simulateMatch(event.matchId());
        } catch (Exception e) {
            log.error("Failed to simulate match {}: {}", event.matchId(), e.getMessage(), e);
            throw e;
        }
    }
}
