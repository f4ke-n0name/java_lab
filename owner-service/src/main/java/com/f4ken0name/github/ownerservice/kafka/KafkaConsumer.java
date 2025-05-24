package com.f4ken0name.github.ownerservice.kafka;

import com.f4ken0name.github.ownerservice.dto.OwnerDto;
import com.f4ken0name.github.ownerservice.services.OwnerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;


@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaConsumer {
    private final OwnerService ownerService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private final Map<String, CompletableFuture<?>> pendingResponses = new ConcurrentHashMap<>();

    @KafkaListener(topics = "owner-requests")
    public void handleRequest(Map<String, Object> request) {
        String operation = (String) request.get("operation");
        String correlationId = (String) request.get("correlationId");
        Map<String, Object> data = (Map<String, Object>) request.get("data");

        try {
            Object result = switch (operation) {
                case "getById" -> ownerService.searchById((Long) data.get("id"));
                case "create" -> ownerService.addOwner(toDto(data));
                case "update" -> ownerService.updateOwner(toDto(data));
                case "delete" -> {
                    ownerService.deleteOwner((Long) data.get("id"));
                    yield null;
                }
                default -> throw new UnsupportedOperationException("Unknown operation: " + operation);
            };

            // Отправляем ответ (если нужен)
            if (correlationId != null) {
                kafkaTemplate.send("owner-responses", Map.of(
                        "correlationId", correlationId,
                        "result", result
                ));
            }
        } catch (Exception e) {
            log.error("Kafka request failed: {}", correlationId, e);
            if (correlationId != null) {
                kafkaTemplate.send("owner-errors", Map.of(
                        "correlationId", correlationId,
                        "error", e.getMessage()
                ));
            }
        }
    }
    public void sendOwnerCreated(Long ownerId, String name) {
        kafkaTemplate.send("owner-events", Map.of(
                "eventId", UUID.randomUUID().toString(),
                "eventType", "OWNER_CREATED",
                "ownerId", ownerId,
                "name", name
        ));
    }

    public void sendOwnerDeleted(Long ownerId) {
        kafkaTemplate.send("owner-events", Map.of(
                "eventId", UUID.randomUUID().toString(),
                "eventType", "OWNER_DELETED",
                "ownerId", ownerId
        ));
    }
    private OwnerDto toDto(Map<String, Object> data) {
        return new OwnerDto(
                (Long) data.get("id"),
                (String) data.get("name"),
                (java.util.Date) data.get("birthday"),
                (List<Long>) data.get("pets")
        );
    }
}
