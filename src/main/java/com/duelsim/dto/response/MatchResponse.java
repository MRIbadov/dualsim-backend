package com.duelsim.dto.response;

import com.duelsim.domain.entity.Match;
import com.duelsim.domain.enums.MatchStatus;
import java.time.Instant;
import java.util.UUID;

public record MatchResponse(
    UUID id,
    UUID player1Id,
    String player1Username,
    UUID player2Id,
    String player2Username,
    UUID winnerId,
    MatchStatus status,
    int player1RatingBefore,
    int player2RatingBefore,
    int player1RatingAfter,
    int player2RatingAfter,
    Instant createdAt,
    Instant completedAt
) {
    public static MatchResponse from(Match match) {
        return new MatchResponse(
            match.getId(),
            match.getPlayer1().getId(),
            match.getPlayer1().getUsername(),
            match.getPlayer2().getId(),
            match.getPlayer2().getUsername(),
            match.getWinner() != null ? match.getWinner().getId() : null,
            match.getStatus(),
            match.getPlayer1RatingBefore(),
            match.getPlayer2RatingBefore(),
            match.getPlayer1RatingAfter(),
            match.getPlayer2RatingAfter(),
            match.getCreatedAt(),
            match.getCompletedAt()
        );
    }
}
