package com.duelsim.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "duelsim")
public class GameProperties {

    private Matchmaking matchmaking = new Matchmaking();
    private Elo elo = new Elo();

    public Matchmaking getMatchmaking() { return matchmaking; }
    public void setMatchmaking(Matchmaking matchmaking) { this.matchmaking = matchmaking; }
    public Elo getElo() { return elo; }
    public void setElo(Elo elo) { this.elo = elo; }

    public static class Matchmaking {
        private long intervalMs = 5000;
        private int ratingTolerance = 200;

        public long getIntervalMs() { return intervalMs; }
        public void setIntervalMs(long intervalMs) { this.intervalMs = intervalMs; }
        public int getRatingTolerance() { return ratingTolerance; }
        public void setRatingTolerance(int ratingTolerance) { this.ratingTolerance = ratingTolerance; }
    }

    public static class Elo {
        private int kFactor = 32;
        private int baseRating = 1000;

        public int getKFactor() { return kFactor; }
        public void setKFactor(int kFactor) { this.kFactor = kFactor; }
        public int getBaseRating() { return baseRating; }
        public void setBaseRating(int baseRating) { this.baseRating = baseRating; }
    }
}
