package com.duelsim.dto.response;

import com.duelsim.domain.entity.QueueEntry;
import com.duelsim.domain.enums.QueueStatus;
import java.time.Instant;
import java.util.UUID;

public record QueueResponse(
    UUID id,
    UUID playerId,
    String playerUsername,
    QueueStatus status,
    Instant joinedAt
) {
    public static QueueResponse from(QueueEntry entry) {
        return new QueueResponse(
            entry.getId(),
            entry.getPlayer().getId(),
            entry.getPlayer().getUsername(),
            entry.getStatus(),
            entry.getJoinedAt()
        );
    }
}
