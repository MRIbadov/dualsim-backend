package com.duelsim.service;

import com.duelsim.dto.request.JoinQueueRequest;
import com.duelsim.dto.response.QueueResponse;

public interface QueueService {

    QueueResponse joinQueue(JoinQueueRequest request);

    void processMatchmaking();
}
