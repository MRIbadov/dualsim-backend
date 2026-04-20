package com.duelsim.controller;

import com.duelsim.dto.request.JoinQueueRequest;
import com.duelsim.dto.response.QueueResponse;
import com.duelsim.service.QueueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/queue")
public class QueueController {

    private final QueueService queueService;

    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }

    @PostMapping("/join")
    public ResponseEntity<QueueResponse> joinQueue(@Valid @RequestBody JoinQueueRequest request) {
        QueueResponse response = queueService.joinQueue(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }
}
