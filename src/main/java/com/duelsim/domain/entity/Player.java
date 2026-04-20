package com.duelsim.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "players", indexes = {
    @Index(name = "idx_player_username", columnList = "username", unique = true),
    @Index(name = "idx_player_rating", columnList = "rating")
})
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private int rating;

    @Column(nullable = false)
    private int wins;

    @Column(nullable = false)
    private int losses;

    @Column(nullable = false)
    private int draws;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Player() {}

    public Player(String username, int baseRating) {
        this.username = username;
        this.rating = baseRating;
        this.wins = 0;
        this.losses = 0;
        this.draws = 0;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void applyWin(int ratingChange) {
        this.wins++;
        this.rating += ratingChange;
    }

    public void applyLoss(int ratingChange) {
        this.losses++;
        this.rating = Math.max(0, this.rating - ratingChange);
    }

    public int totalGames() {
        return wins + losses + draws;
    }

    public UUID getId() { return id; }
    public String getUsername() { return username; }
    public int getRating() { return rating; }
    public int getWins() { return wins; }
    public int getLosses() { return losses; }
    public int getDraws() { return draws; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
