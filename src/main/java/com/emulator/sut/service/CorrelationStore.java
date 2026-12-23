package com.emulator.sut.service;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
public class CorrelationStore {

    private final Map<String, CompletableFuture<ResponseEntity<?>>> pendingRequests = new ConcurrentHashMap<>();

    public CompletableFuture<ResponseEntity<?>> register(String mdmid) {
        CompletableFuture<ResponseEntity<?>> future = new CompletableFuture<>();
        pendingRequests.put(mdmid, future);
        return future;
    }

    public boolean complete(String mdmid, ResponseEntity<?> response) {
        CompletableFuture<ResponseEntity<?>> future = pendingRequests.remove(mdmid);
        if (future != null) {
            return future.complete(response);
        }
        return false;
    }

    public void cleanup() {
        long timeout = System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(5);
        pendingRequests.entrySet().removeIf(entry -> {
            if (entry.getValue().isDone() || entry.getValue().isCancelled()) {
                return true;
            }
            return false;
        });
    }
}