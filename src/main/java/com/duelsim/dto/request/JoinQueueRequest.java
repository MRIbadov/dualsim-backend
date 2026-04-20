package com.duelsim.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record JoinQueueRequest(
    @NotNull(message = "Player ID is required")
    UUID playerId
) {}
