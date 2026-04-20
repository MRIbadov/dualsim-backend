package com.duelsim.domain.entity;

import com.duelsim.domain.enums.MatchStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "matches", indexes = {
    @Index(name = "idx_match_player1", columnList = "player1_id"),
    @Index(name = "idx_match_player2", columnList = "player2_id"),
    @Index(name = "idx_match_status", columnList = "status"),
    @Index(name = "idx_match_created", columnList = "created_at")
})
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player1_id", nullable = false)
    private Player player1;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player2_id", nullable = false)
    private Player player2;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_id")
    private Player winner;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MatchStatus status;

    @Column(name = "player1_rating_before")
    private int player1RatingBefore;

    @Column(name = "player2_rating_before")
    private int player2RatingBefore;

    @Column(name = "player1_rating_after")
    private int player1RatingAfter;

    @Column(name = "player2_rating_after")
    private int player2RatingAfter;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    protected Match() {}

    public Match(Player player1, Player player2) {
        this.player1 = player1;
        this.player2 = player2;
        this.status = MatchStatus.PENDING;
        this.player1RatingBefore = player1.getRating();
        this.player2RatingBefore = player2.getRating();
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public void complete(Player winner, int p1RatingAfter, int p2RatingAfter) {
        this.winner = winner;
        this.player1RatingAfter = p1RatingAfter;
        this.player2RatingAfter = p2RatingAfter;
        this.status = MatchStatus.COMPLETED;
        this.completedAt = Instant.now();
    }

    public void markInProgress() {
        this.status = MatchStatus.IN_PROGRESS;
    }

    public UUID getId() { return id; }
    public Player getPlayer1() { return player1; }
    public Player getPlayer2() { return player2; }
    public Player getWinner() { return winner; }
    public MatchStatus getStatus() { return status; }
    public int getPlayer1RatingBefore() { return player1RatingBefore; }
    public int getPlayer2RatingBefore() { return player2RatingBefore; }
    public int getPlayer1RatingAfter() { return player1RatingAfter; }
    public int getPlayer2RatingAfter() { return player2RatingAfter; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getCompletedAt() { return completedAt; }
}
