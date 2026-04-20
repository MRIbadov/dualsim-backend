package com.duelsim.service;

import com.duelsim.dto.response.MatchResponse;

import java.util.UUID;

public interface MatchService {

    MatchResponse getMatch(UUID id);

    void simulateMatch(UUID matchId);
}
