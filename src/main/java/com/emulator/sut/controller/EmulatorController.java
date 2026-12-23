package com.emulator.sut.controller;

import com.emulator.sut.dto.EmulatorResponse;
import com.emulator.sut.dto.IncomingRequest;
import com.emulator.sut.service.KafkaProducerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmulatorController {

    private final KafkaProducerService producerService;
    private final ObjectMapper objectMapper;
    private final String topicIn;
    private final String topicOut;
    private final String topicRs;

    public EmulatorController(KafkaProducerService producerService,
                              ObjectMapper objectMapper,
                              @Value("${app.kafka.topic-in}") String topicIn,
                              @Value("${app.kafka.topic-out}") String topicOut,
                              @Value("${app.kafka.topic-rs}") String topicRs) {
        this.producerService = producerService;
        this.objectMapper = objectMapper;
        this.topicIn = topicIn;
        this.topicOut = topicOut;
        this.topicRs = topicRs;
    }

    @PostMapping("/api/emulate/in")
    public ResponseEntity<String> emulateIn(@RequestBody IncomingRequest request) throws Exception {
        String mdmid = request.getId();
        String message = objectMapper.writeValueAsString(request);
        producerService.send(topicIn, mdmid, message);
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/api/emulate/out")
    public ResponseEntity<EmulatorResponse> emulateOut(@RequestBody IncomingRequest request) throws Exception {
        String mdmid = request.getId();
        String transactionName = request.getTransaction_name();
        String message = objectMapper.writeValueAsString(request);
        producerService.send(topicOut, mdmid, message);

        if (transactionName != null && transactionName.contains("prepared")) {
            return ResponseEntity.ok(new EmulatorResponse(mdmid, "prepared"));
        } else if (transactionName != null && transactionName.contains("error")) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new EmulatorResponse(mdmid, "error"));
        }
        return ResponseEntity.ok(new EmulatorResponse(mdmid, "sent"));
    }

    @PostMapping("/api/emulate/rs")
    public ResponseEntity<EmulatorResponse> emulateRs(@RequestBody IncomingRequest request) throws Exception {
        String mdmid = request.getId();
        String transactionName = request.getTransaction_name();
        String message = objectMapper.writeValueAsString(request);
        producerService.send(topicRs, mdmid, message);

        if (transactionName != null && transactionName.contains("execute")) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new EmulatorResponse(mdmid, "execute"));
        } else if (transactionName != null && (transactionName.contains("error_response") || transactionName.contains("error response"))) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new EmulatorResponse(mdmid, "error response"));
        }
        return ResponseEntity.ok(new EmulatorResponse(mdmid, "sent"));
    }
}