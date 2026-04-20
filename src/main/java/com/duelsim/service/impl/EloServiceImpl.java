package com.duelsim.service.impl;

import com.duelsim.config.GameProperties;
import com.duelsim.service.EloService;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class EloServiceImpl implements EloService {

    private final int kFactor;

    public EloServiceImpl(GameProperties properties) {
        this.kFactor = properties.getElo().getKFactor();
    }

    @Override
    public double expectedScore(int playerRating, int opponentRating) {
        return 1.0 / (1.0 + Math.pow(10.0, (opponentRating - playerRating) / 400.0));
    }

    @Override
    public int ratingChange(int playerRating, int opponentRating, double actualScore) {
        double expected = expectedScore(playerRating, opponentRating);
        return (int) Math.round(kFactor * (actualScore - expected));
    }

    @Override
    public boolean determineWinner(int player1Rating, int player2Rating) {
        double p1WinProbability = expectedScore(player1Rating, player2Rating);
        return ThreadLocalRandom.current().nextDouble() < p1WinProbability;
    }
}
