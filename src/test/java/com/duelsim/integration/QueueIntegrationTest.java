package com.duelsim.integration;

import com.duelsim.domain.entity.Player;
import com.duelsim.dto.request.JoinQueueRequest;
import com.duelsim.repository.PlayerRepository;
import com.duelsim.repository.QueueEntryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class QueueIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private QueueEntryRepository queueEntryRepository;

    @BeforeEach
    void setUp() {
        queueEntryRepository.deleteAll();
        playerRepository.deleteAll();
    }

    @Test
    void joinQueue_duplicateJoin_returns409() throws Exception {
        Player player = playerRepository.save(new Player("queue_user", 1000));
        JoinQueueRequest request = new JoinQueueRequest(player.getId());

        mockMvc.perform(post("/queue/join")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isAccepted())
            .andExpect(jsonPath("$.playerUsername").value("queue_user"));

        mockMvc.perform(post("/queue/join")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.error", containsString("already in the queue")));
    }

    @Test
    void joinQueue_missingPlayer_returns404() throws Exception {
        JoinQueueRequest request = new JoinQueueRequest(java.util.UUID.randomUUID());

        mockMvc.perform(post("/queue/join")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error", containsString("Player not found")));
    }
}
