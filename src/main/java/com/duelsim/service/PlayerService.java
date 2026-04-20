package com.duelsim.service;

import com.duelsim.dto.request.CreatePlayerRequest;
import com.duelsim.dto.response.LeaderboardEntry;
import com.duelsim.dto.response.PlayerResponse;

import java.util.List;
import java.util.UUID;

public interface PlayerService {

    PlayerResponse createPlayer(CreatePlayerRequest request);

    PlayerResponse getPlayer(UUID id);

    List<LeaderboardEntry> getLeaderboard(int limit);
}
