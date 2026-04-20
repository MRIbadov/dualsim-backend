package com.duelsim.service;

import com.duelsim.domain.entity.Match;
import com.duelsim.domain.entity.Player;
import com.duelsim.domain.enums.MatchStatus;
import com.duelsim.exception.ResourceNotFoundException;
import com.duelsim.repository.MatchRepository;
import com.duelsim.repository.PlayerRepository;
import com.duelsim.service.impl.MatchServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchServiceTest {

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private EloService eloService;

    private MatchService matchService;

    @BeforeEach
    void setUp() {
        matchService = new MatchServiceImpl(matchRepository, playerRepository, eloService);
    }

    @Test
    void simulateMatch_pendingMatch_completesSuccessfully() {
        Player p1 = new Player("alice", 1000);
        Player p2 = new Player("bob", 1000);
        Match match = new Match(p1, p2);
        UUID matchId = UUID.randomUUID();

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
        when(eloService.determineWinner(1000, 1000)).thenReturn(true);
        when(eloService.ratingChange(eq(1000), eq(1000), eq(1.0))).thenReturn(16);
        when(eloService.ratingChange(eq(1000), eq(1000), eq(0.0))).thenReturn(-16);
        when(playerRepository.save(any(Player.class))).thenAnswer(inv -> inv.getArgument(0));
        when(matchRepository.save(any(Match.class))).thenAnswer(inv -> inv.getArgument(0));

        matchService.simulateMatch(matchId);

        assertEquals(MatchStatus.COMPLETED, match.getStatus());
        assertNotNull(match.getWinner());
        assertEquals(1, p1.getWins());
        assertEquals(1, p2.getLosses());
        verify(playerRepository, times(2)).save(any(Player.class));
        verify(matchRepository).save(match);
    }

    @Test
    void simulateMatch_nonPendingMatch_skipsSimulation() {
        Player p1 = new Player("alice", 1000);
        Player p2 = new Player("bob", 1000);
        Match match = new Match(p1, p2);
        match.complete(p1, 1016, 984);
        UUID matchId = UUID.randomUUID();

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));

        matchService.simulateMatch(matchId);

        verify(eloService, never()).determineWinner(anyInt(), anyInt());
        verify(playerRepository, never()).save(any());
    }

    @Test
    void simulateMatch_nonExistentMatch_throwsException() {
        UUID matchId = UUID.randomUUID();
        when(matchRepository.findById(matchId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> matchService.simulateMatch(matchId));
    }

    @Test
    void getMatch_existingMatch_returnsResponse() {
        Player p1 = new Player("alice", 1000);
        Player p2 = new Player("bob", 1000);
        Match match = new Match(p1, p2);
        UUID matchId = UUID.randomUUID();

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));

        var response = matchService.getMatch(matchId);

        assertEquals("alice", response.player1Username());
        assertEquals("bob", response.player2Username());
        assertEquals(MatchStatus.PENDING, response.status());
    }
}
