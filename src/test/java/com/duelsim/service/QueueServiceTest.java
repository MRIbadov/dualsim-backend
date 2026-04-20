package com.duelsim.service;

import com.duelsim.config.GameProperties;
import com.duelsim.domain.entity.Player;
import com.duelsim.domain.entity.QueueEntry;
import com.duelsim.domain.enums.QueueStatus;
import com.duelsim.dto.request.JoinQueueRequest;
import com.duelsim.exception.ConflictException;
import com.duelsim.exception.ResourceNotFoundException;
import com.duelsim.repository.MatchRepository;
import com.duelsim.repository.PlayerRepository;
import com.duelsim.repository.QueueEntryRepository;
import com.duelsim.service.impl.QueueServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QueueServiceTest {

    @Mock
    private QueueEntryRepository queueEntryRepository;

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private MatchService matchService;

    private QueueService queueService;

    @BeforeEach
    void setUp() {
        GameProperties properties = new GameProperties();
        queueService = new QueueServiceImpl(
            queueEntryRepository,
            playerRepository,
            matchRepository,
            matchService,
            null,
            properties
        );
    }

    @Test
    void joinQueue_missingPlayer_throwsNotFound() {
        UUID playerId = UUID.randomUUID();
        when(playerRepository.findByIdForUpdate(playerId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> queueService.joinQueue(new JoinQueueRequest(playerId)));
        verify(queueEntryRepository, never()).save(any());
    }

    @Test
    void joinQueue_playerAlreadyWaiting_throwsConflict() {
        UUID playerId = UUID.randomUUID();
        Player player = new Player("queued", 1000);
        when(playerRepository.findByIdForUpdate(playerId)).thenReturn(Optional.of(player));
        when(queueEntryRepository.existsByPlayerIdAndStatus(any(), eq(QueueStatus.WAITING))).thenReturn(true);

        assertThrows(ConflictException.class, () -> queueService.joinQueue(new JoinQueueRequest(playerId)));
        verify(queueEntryRepository, never()).save(any());
    }

    @Test
    void joinQueue_validRequest_savesQueueEntry() {
        UUID playerId = UUID.randomUUID();
        Player player = new Player("ready", 1000);
        QueueEntry queueEntry = new QueueEntry(player);

        when(playerRepository.findByIdForUpdate(playerId)).thenReturn(Optional.of(player));
        when(queueEntryRepository.existsByPlayerIdAndStatus(any(), eq(QueueStatus.WAITING))).thenReturn(false);
        when(queueEntryRepository.save(any(QueueEntry.class))).thenReturn(queueEntry);

        var response = queueService.joinQueue(new JoinQueueRequest(playerId));

        assertEquals("ready", response.playerUsername());
        assertEquals(QueueStatus.WAITING, response.status());
        verify(queueEntryRepository).save(any(QueueEntry.class));
    }
}
