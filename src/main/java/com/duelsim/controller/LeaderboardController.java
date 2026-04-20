package com.duelsim.controller;

import com.duelsim.dto.response.LeaderboardEntry;
import com.duelsim.service.PlayerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/leaderboard")
public class LeaderboardController {

    private final PlayerService playerService;

    public LeaderboardController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping
    public ResponseEntity<List<LeaderboardEntry>> getLeaderboard(
            @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(playerService.getLeaderboard(Math.min(limit, 100)));
    }
}
