package com.duelsim.domain.entity;

import com.duelsim.domain.enums.QueueStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "queue_entries", indexes = {
    @Index(name = "idx_queue_status", columnList = "status"),
    @Index(name = "idx_queue_player", columnList = "player_id"),
    @Index(name = "idx_queue_joined", columnList = "joined_at")
})
public class QueueEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QueueStatus status;

    @Column(name = "rating_at_join")
    private int ratingAtJoin;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    @Column(name = "matched_at")
    private Instant matchedAt;

    protected QueueEntry() {}

    public QueueEntry(Player player) {
        this.player = player;
        this.status = QueueStatus.WAITING;
        this.ratingAtJoin = player.getRating();
    }

    @PrePersist
    protected void onCreate() {
        this.joinedAt = Instant.now();
    }

    public void markMatched() {
        this.status = QueueStatus.MATCHED;
        this.matchedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Player getPlayer() { return player; }
    public QueueStatus getStatus() { return status; }
    public int getRatingAtJoin() { return ratingAtJoin; }
    public Instant getJoinedAt() { return joinedAt; }
    public Instant getMatchedAt() { return matchedAt; }
}
