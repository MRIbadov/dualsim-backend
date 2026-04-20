package com.duelsim.event;

import java.io.Serializable;
import java.util.UUID;

public record MatchCreatedEvent(
    UUID matchId,
    UUID player1Id,
    UUID player2Id,
    int player1Rating,
    int player2Rating
) implements Serializable {}
