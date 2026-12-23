package com.emulator.sut.service;

import com.emulator.sut.dto.EmulatorResponse;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumerService.class);

    private final CorrelationStore correlationStore;

    public KafkaConsumerService(CorrelationStore correlationStore) {
        this.correlationStore = correlationStore;
    }

    @KafkaListener(topics = "${app.kafka.topic-out}")
    public void onOutMessage(ConsumerRecord<String, String> record) {
        String mdmid = record.key();
        String body = record.value();
        log.info("Received on OUT topic: mdmid={}, body={}", mdmid, body);

        if (body != null && body.contains("prepared")) {
            EmulatorResponse resp = new EmulatorResponse(mdmid, "prepared");
            correlationStore.complete(mdmid, ResponseEntity.ok(resp));
        } else if (body != null && body.contains("error")) {
            EmulatorResponse resp = new EmulatorResponse(mdmid, "error");
            correlationStore.complete(mdmid, ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resp));
        }
    }

    @KafkaListener(topics = "${app.kafka.topic-rs}")
    public void onRsMessage(ConsumerRecord<String, String> record) {
        String mdmid = record.key();
        String body = record.value();
        log.info("Received on RS topic: mdmid={}, body={}", mdmid, body);

        if (body != null && body.contains("execute")) {
            EmulatorResponse resp = new EmulatorResponse(mdmid, "execute");
            correlationStore.complete(mdmid, ResponseEntity.status(HttpStatus.CREATED).body(resp));
        } else if (body != null && body.contains("error response")) {
            EmulatorResponse resp = new EmulatorResponse(mdmid, "error response");
            correlationStore.complete(mdmid, ResponseEntity.status(HttpStatus.CONFLICT).body(resp));
        }
    }
}