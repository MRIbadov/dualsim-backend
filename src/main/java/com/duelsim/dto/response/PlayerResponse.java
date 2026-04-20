package com.duelsim.dto.response;

import com.duelsim.domain.entity.Player;
import java.time.Instant;
import java.util.UUID;

public record PlayerResponse(
    UUID id,
    String username,
    int rating,
    int wins,
    int losses,
    int draws,
    int totalGames,
    Instant createdAt
) {
    public static PlayerResponse from(Player player) {
        return new PlayerResponse(
            player.getId(),
            player.getUsername(),
            player.getRating(),
            player.getWins(),
            player.getLosses(),
            player.getDraws(),
            player.totalGames(),
            player.getCreatedAt()
        );
    }
}
