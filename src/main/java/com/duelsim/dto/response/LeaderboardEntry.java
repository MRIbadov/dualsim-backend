package com.duelsim.dto.response;

import com.duelsim.domain.entity.Player;
import java.util.UUID;

public record LeaderboardEntry(
    int rank,
    UUID playerId,
    String username,
    int rating,
    int wins,
    int losses,
    int totalGames
) {
    public static LeaderboardEntry from(Player player, int rank) {
        return new LeaderboardEntry(
            rank,
            player.getId(),
            player.getUsername(),
            player.getRating(),
            player.getWins(),
            player.getLosses(),
            player.totalGames()
        );
    }
}
