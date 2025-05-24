package com.f4ken0name.github.webgateway.kafka;

import com.f4ken0name.github.webgateway.dto.OwnerDto;
import com.f4ken0name.github.webgateway.dto.PetDto;
import com.f4ken0name.github.webgateway.utils.RestResponsePage;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class KafkaConsumer {
    private final KafkaResponseHandler responseHandler;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "owner-responses")
    @SuppressWarnings("unchecked")
    public void handleOwnerResponse(Map<String, Object> response) {
        String operation = (String) response.get("operation");
        String correlationId = "owner-response-" + operation;
        Object data = response.get("data");

        try {
            switch (operation) {
                case "getAll":
                case "searchByName":
                case "searchByBirthday":
                case "getAllSortedByName":
                case "getAllSortedByBirthday":
                case "searchWithFilters":
                    Page<OwnerDto> page = objectMapper.convertValue(data, new TypeReference<Page<OwnerDto>>() {});
                    responseHandler.completeCallback(correlationId, page);
                    break;

                case "getById":
                case "create":
                case "update":
                    OwnerDto owner = objectMapper.convertValue(data, OwnerDto.class);
                    responseHandler.completeCallback(correlationId, owner);
                    break;

                case "delete":
                    responseHandler.completeCallback(correlationId, null);
                    break;

                default:
                    throw new IllegalArgumentException("Unknown operation: " + operation);
            }
        } catch (Exception e) {
            responseHandler.completeExceptionally(correlationId, e);
        }
    }
    @KafkaListener(topics = "pets-responses")
    @SuppressWarnings("unchecked")
    public void handlePetResponse(Map<String, Object> response) {
        String correlationId = (String) response.get("correlationId");
        boolean isPage = Boolean.TRUE.equals(response.get("isPage"));
        Object data = response.get("data");

        try {
            if (isPage) {
                Page<PetDto> page = objectMapper.convertValue(data,
                        new TypeReference<RestResponsePage<PetDto>>() {});
                responseHandler.completeCallback(correlationId, page);
            } else {
                Object result = objectMapper.convertValue(data,
                        objectMapper.constructType(Class.forName((String) response.get("responseType"))));
                responseHandler.completeCallback(correlationId, result);
            }
        } catch (Exception e) {
            responseHandler.completeExceptionally(correlationId, e);
        }
    }
}