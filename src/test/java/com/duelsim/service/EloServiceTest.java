package com.duelsim.service;

import com.duelsim.config.GameProperties;
import com.duelsim.service.impl.EloServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EloServiceTest {

    private EloService eloService;

    @BeforeEach
    void setUp() {
        GameProperties properties = new GameProperties();
        GameProperties.Elo elo = new GameProperties.Elo();
        elo.setKFactor(32);
        properties.setElo(elo);
        eloService = new EloServiceImpl(properties);
    }

    @Test
    void expectedScore_equalRatings_returns50Percent() {
        double expected = eloService.expectedScore(1000, 1000);
        assertEquals(0.5, expected, 0.001);
    }

    @Test
    void expectedScore_higherRating_returnsAbove50() {
        double expected = eloService.expectedScore(1200, 1000);
        assertTrue(expected > 0.5);
        assertTrue(expected < 1.0);
    }

    @Test
    void expectedScore_lowerRating_returnsBelow50() {
        double expected = eloService.expectedScore(800, 1000);
        assertTrue(expected < 0.5);
        assertTrue(expected > 0.0);
    }

    @Test
    void expectedScore_symmetricProbabilities() {
        double p1Expected = eloService.expectedScore(1200, 1000);
        double p2Expected = eloService.expectedScore(1000, 1200);
        assertEquals(1.0, p1Expected + p2Expected, 0.001);
    }

    @Test
    void ratingChange_winAgainstEqualOpponent_gains16() {
        int change = eloService.ratingChange(1000, 1000, 1.0);
        assertEquals(16, change);
    }

    @Test
    void ratingChange_lossAgainstEqualOpponent_lossesMinus16() {
        int change = eloService.ratingChange(1000, 1000, 0.0);
        assertEquals(-16, change);
    }

    @Test
    void ratingChange_winAgainstWeakerOpponent_gainsLess() {
        int changeVsEqual = eloService.ratingChange(1200, 1200, 1.0);
        int changeVsWeaker = eloService.ratingChange(1200, 800, 1.0);
        assertTrue(changeVsWeaker < changeVsEqual);
    }

    @Test
    void ratingChange_winAgainstStrongerOpponent_gainsMore() {
        int changeVsEqual = eloService.ratingChange(800, 800, 1.0);
        int changeVsStronger = eloService.ratingChange(800, 1200, 1.0);
        assertTrue(changeVsStronger > changeVsEqual);
    }

    @Test
    void determineWinner_overManyTrials_higherRatedWinsMoreOften() {
        int p1Wins = 0;
        int trials = 10_000;

        for (int i = 0; i < trials; i++) {
            if (eloService.determineWinner(1400, 1000)) {
                p1Wins++;
            }
        }

        double winRate = (double) p1Wins / trials;
        assertTrue(winRate > 0.8, "Higher rated player should win >80% but won " + (winRate * 100) + "%");
        assertTrue(winRate < 1.0, "Should not win 100%");
    }
}
