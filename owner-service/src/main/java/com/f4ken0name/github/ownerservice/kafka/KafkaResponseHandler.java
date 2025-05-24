package com.f4ken0name.github.ownerservice.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
public class KafkaResponseHandler {

    private final Map<String, CompletableFuture<?>> pendingResponses = new ConcurrentHashMap<>();

    public <T> void register(String correlationId, CompletableFuture<T> future, long timeoutMillis) {
        pendingResponses.put(correlationId, future);
        future.orTimeout(timeoutMillis, java.util.concurrent.TimeUnit.MILLISECONDS)
                .whenComplete((result, ex) -> {
                    if (ex instanceof TimeoutException) {
                        pendingResponses.remove(correlationId);
                        log.warn("Request timed out: {}", correlationId);
                    }
                });
    }

    @SuppressWarnings("unchecked")
    public <T> void complete(String correlationId, T result) {
        CompletableFuture<T> future = (CompletableFuture<T>) pendingResponses.remove(correlationId);
        if (future != null) {
            future.complete(result);
        } else {
            log.warn("No pending response for correlationId: {}", correlationId);
        }
    }

    public void completeExceptionally(String correlationId, Throwable ex) {
        CompletableFuture<?> future = pendingResponses.remove(correlationId);
        if (future != null) {
            future.completeExceptionally(ex);
        } else {
            log.warn("No pending response for correlationId: {}", correlationId);
        }
    }

    public void cleanup() {
        pendingResponses.forEach((correlationId, future) -> {
            if (!future.isDone()) {
                future.completeExceptionally(new RuntimeException("Service shutdown"));
            }
        });
        pendingResponses.clear();
    }
}