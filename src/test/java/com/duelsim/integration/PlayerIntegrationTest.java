package com.duelsim.integration;

import com.duelsim.dto.request.CreatePlayerRequest;
import com.duelsim.repository.PlayerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PlayerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PlayerRepository playerRepository;

    @BeforeEach
    void setUp() {
        playerRepository.deleteAll();
    }

    @Test
    void createPlayer_validRequest_returns201() throws Exception {
        CreatePlayerRequest request = new CreatePlayerRequest("newplayer");

        mockMvc.perform(post("/players")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.username").value("newplayer"))
            .andExpect(jsonPath("$.rating").value(1000))
            .andExpect(jsonPath("$.wins").value(0))
            .andExpect(jsonPath("$.losses").value(0))
            .andExpect(jsonPath("$.id").isNotEmpty());
    }

    @Test
    void createPlayer_duplicateUsername_returns409() throws Exception {
        CreatePlayerRequest request = new CreatePlayerRequest("duplicate");

        mockMvc.perform(post("/players")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/players")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.error", containsString("already taken")));
    }

    @Test
    void createPlayer_blankUsername_returns400() throws Exception {
        CreatePlayerRequest request = new CreatePlayerRequest("");

        mockMvc.perform(post("/players")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void getPlayer_existingPlayer_returns200() throws Exception {
        CreatePlayerRequest request = new CreatePlayerRequest("fetchme");

        String response = mockMvc.perform(post("/players")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andReturn().getResponse().getContentAsString();

        String id = objectMapper.readTree(response).get("id").asText();

        mockMvc.perform(get("/players/" + id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value("fetchme"))
            .andExpect(jsonPath("$.rating").value(1000));
    }

    @Test
    void getPlayer_nonExistingPlayer_returns404() throws Exception {
        mockMvc.perform(get("/players/00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound());
    }

    @Test
    void getLeaderboard_multiplePlayers_returnsSortedByRating() throws Exception {
        mockMvc.perform(post("/players")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new CreatePlayerRequest("player_a"))))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/players")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new CreatePlayerRequest("player_b"))))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/leaderboard"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].rank").value(1))
            .andExpect(jsonPath("$[1].rank").value(2));
    }
}
