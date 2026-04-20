package com.duelsim.service;

import com.duelsim.config.GameProperties;
import com.duelsim.domain.entity.Player;
import com.duelsim.dto.request.CreatePlayerRequest;
import com.duelsim.dto.response.LeaderboardEntry;
import com.duelsim.dto.response.PlayerResponse;
import com.duelsim.exception.ConflictException;
import com.duelsim.exception.ResourceNotFoundException;
import com.duelsim.repository.PlayerRepository;
import com.duelsim.service.impl.PlayerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    @Mock
    private PlayerRepository playerRepository;

    private PlayerService playerService;

    @BeforeEach
    void setUp() {
        GameProperties props = new GameProperties();
        GameProperties.Elo elo = new GameProperties.Elo();
        elo.setBaseRating(1000);
        props.setElo(elo);
        playerService = new PlayerServiceImpl(playerRepository, props);
    }

    @Test
    void createPlayer_validUsername_returnsPlayerWithBaseRating() {
        Player saved = new Player("testuser", 1000);
        when(playerRepository.existsByUsername("testuser")).thenReturn(false);
        when(playerRepository.save(any(Player.class))).thenReturn(saved);

        PlayerResponse response = playerService.createPlayer(new CreatePlayerRequest("testuser"));

        assertEquals("testuser", response.username());
        assertEquals(1000, response.rating());
        assertEquals(0, response.wins());
        verify(playerRepository).save(any(Player.class));
    }

    @Test
    void createPlayer_duplicateUsername_throwsException() {
        when(playerRepository.existsByUsername("taken")).thenReturn(true);

        assertThrows(ConflictException.class,
            () -> playerService.createPlayer(new CreatePlayerRequest("taken")));

        verify(playerRepository, never()).save(any());
    }

    @Test
    void getPlayer_existingId_returnsPlayer() {
        UUID id = UUID.randomUUID();
        Player player = new Player("existinguser", 1200);
        when(playerRepository.findById(id)).thenReturn(Optional.of(player));

        PlayerResponse response = playerService.getPlayer(id);

        assertEquals("existinguser", response.username());
        assertEquals(1200, response.rating());
    }

    @Test
    void getPlayer_nonExistingId_throwsException() {
        UUID id = UUID.randomUUID();
        when(playerRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> playerService.getPlayer(id));
    }

    @Test
    void getLeaderboard_returnsRankedPlayers() {
        Player p1 = new Player("top", 1500);
        Player p2 = new Player("mid", 1200);
        Player p3 = new Player("low", 900);
        when(playerRepository.findTopPlayers(PageRequest.of(0, 10))).thenReturn(List.of(p1, p2, p3));

        List<LeaderboardEntry> leaderboard = playerService.getLeaderboard(10);

        assertEquals(3, leaderboard.size());
        assertEquals(1, leaderboard.get(0).rank());
        assertEquals("top", leaderboard.get(0).username());
        assertEquals(2, leaderboard.get(1).rank());
        assertEquals(3, leaderboard.get(2).rank());
    }
}
