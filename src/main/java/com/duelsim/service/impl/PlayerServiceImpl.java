package com.duelsim.service.impl;

import com.duelsim.config.GameProperties;
import com.duelsim.domain.entity.Player;
import com.duelsim.dto.request.CreatePlayerRequest;
import com.duelsim.dto.response.LeaderboardEntry;
import com.duelsim.dto.response.PlayerResponse;
import com.duelsim.exception.ConflictException;
import com.duelsim.exception.ResourceNotFoundException;
import com.duelsim.repository.PlayerRepository;
import com.duelsim.service.PlayerService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository playerRepository;
    private final int baseRating;

    public PlayerServiceImpl(PlayerRepository playerRepository, GameProperties properties) {
        this.playerRepository = playerRepository;
        this.baseRating = properties.getElo().getBaseRating();
    }

    @Override
    @Transactional
    public PlayerResponse createPlayer(CreatePlayerRequest request) {
        if (playerRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username '" + request.username() + "' is already taken");
        }

        Player player = new Player(request.username(), baseRating);
        Player saved = playerRepository.save(player);
        return PlayerResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PlayerResponse getPlayer(UUID id) {
        Player player = playerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Player not found: " + id));
        return PlayerResponse.from(player);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaderboardEntry> getLeaderboard(int limit) {
        List<Player> topPlayers = playerRepository.findTopPlayers(PageRequest.of(0, limit));
        AtomicInteger rank = new AtomicInteger(1);
        return topPlayers.stream()
            .map(p -> LeaderboardEntry.from(p, rank.getAndIncrement()))
            .collect(Collectors.toList());
    }
}
