package com.f4ken0name.github.webgateway.kafka;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class KafkaResponseHandler {
    private final Map<String, CompletableFuture<?>> callbacks = new ConcurrentHashMap<>();

    public <T> void registerCallback(String correlationId, CompletableFuture<T> future) {
        callbacks.put(correlationId, future);
    }

    @SuppressWarnings("unchecked")
    public <T> void completeCallback(String correlationId, T result) {
        CompletableFuture<T> future = (CompletableFuture<T>) callbacks.remove(correlationId);
        if (future != null) {
            future.complete(result);
        }
    }
    public void completeExceptionally(String correlationId, Throwable ex) {
        CompletableFuture<?> future = callbacks.remove(correlationId);
        if (future != null) {
            future.completeExceptionally(ex);
        }
    }
    public void removeCallback(String correlationId) {
        callbacks.remove(correlationId);
    }
}