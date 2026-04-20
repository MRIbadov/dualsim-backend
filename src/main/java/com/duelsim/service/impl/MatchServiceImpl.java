package com.duelsim.service.impl;

import com.duelsim.domain.entity.Match;
import com.duelsim.domain.entity.Player;
import com.duelsim.domain.enums.MatchStatus;
import com.duelsim.dto.response.MatchResponse;
import com.duelsim.exception.ResourceNotFoundException;
import com.duelsim.repository.MatchRepository;
import com.duelsim.repository.PlayerRepository;
import com.duelsim.service.EloService;
import com.duelsim.service.MatchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class MatchServiceImpl implements MatchService {

    private static final Logger log = LoggerFactory.getLogger(MatchServiceImpl.class);

    private final MatchRepository matchRepository;
    private final PlayerRepository playerRepository;
    private final EloService eloService;

    public MatchServiceImpl(MatchRepository matchRepository, PlayerRepository playerRepository, EloService eloService) {
        this.matchRepository = matchRepository;
        this.playerRepository = playerRepository;
        this.eloService = eloService;
    }

    @Override
    @Transactional(readOnly = true)
    public MatchResponse getMatch(UUID id) {
        Match match = matchRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + id));
        return MatchResponse.from(match);
    }

    @Override
    @Transactional
    public void simulateMatch(UUID matchId) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + matchId));

        if (match.getStatus() != MatchStatus.PENDING) {
            log.warn("Match {} is not in PENDING state, skipping simulation", matchId);
            return;
        }

        match.markInProgress();

        Player p1 = match.getPlayer1();
        Player p2 = match.getPlayer2();

        boolean player1Wins = eloService.determineWinner(p1.getRating(), p2.getRating());

        Player winner;
        Player loser;
        if (player1Wins) {
            winner = p1;
            loser = p2;
        } else {
            winner = p2;
            loser = p1;
        }

        int winnerGain = eloService.ratingChange(winner.getRating(), loser.getRating(), 1.0);
        int loserLoss = eloService.ratingChange(loser.getRating(), winner.getRating(), 0.0);

        winner.applyWin(winnerGain);
        loser.applyLoss(Math.abs(loserLoss));

        playerRepository.save(winner);
        playerRepository.save(loser);

        match.complete(winner, p1.getRating(), p2.getRating());
        matchRepository.save(match);

        log.info("Match {} completed: {} defeated {} ({} -> {}, {} -> {})",
            matchId,
            winner.getUsername(), loser.getUsername(),
            match.getPlayer1RatingBefore(), match.getPlayer1RatingAfter(),
            match.getPlayer2RatingBefore(), match.getPlayer2RatingAfter());
    }
}
