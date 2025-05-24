package com.f4ken0name.github.webgateway.services;

import com.f4ken0name.github.webgateway.dto.OwnerDto;
import com.f4ken0name.github.webgateway.dto.OwnerDtoPut;
import com.f4ken0name.github.webgateway.kafka.KafkaResponseHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class OwnerMessagingService {
    private static final long RESPONSE_TIMEOUT = 5;
    private static final TimeUnit TIMEOUT_UNIT = TimeUnit.SECONDS;

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaResponseHandler responseHandler;

    public Page<OwnerDto> sendGetAllOwnersRequest(Pageable pageable) {
        return sendOwnerRequest(
                "getAll",
                Map.of("page", pageable.getPageNumber(), "size", pageable.getPageSize()),
                "owner-response-getAll",
                Page.class
        );
    }

    public OwnerDto sendCreateOwnerRequest(OwnerDtoPut ownerDto) {
        return sendOwnerRequest(
                "create",
                Map.of("data", ownerDto),
                "owner-response-create",
                OwnerDto.class
        );
    }

    public OwnerDto sendGetOwnerByIdRequest(Long id) {
        return sendOwnerRequest(
                "getById",
                Map.of("id", id),
                "owner-response-getById",
                OwnerDto.class
        );
    }

    public OwnerDto sendUpdateOwnerRequest(OwnerDtoPut ownerDto) {
        return sendOwnerRequest(
                "update",
                Map.of("data", ownerDto),
                "owner-response-update",
                OwnerDto.class
        );
    }

    public void sendDeleteOwnerRequest(Long id) {
        sendOwnerRequest(
                "delete",
                Map.of("id", id),
                "owner-response-delete",
                Void.class
        );
    }

    public Page<OwnerDto> sendSearchByNameRequest(String name, Pageable pageable) {
        return sendOwnerRequest(
                "searchByName",
                Map.of("name", name, "page", pageable.getPageNumber(), "size", pageable.getPageSize()),
                "owner-response-searchByName",
                Page.class
        );
    }

    public Page<OwnerDto> sendSearchByBirthdayRequest(Date startDate, Date endDate, Pageable pageable) {
        return sendOwnerRequest(
                "searchByBirthday",
                Map.of("startDate", startDate, "endDate", endDate, "page", pageable.getPageNumber(), "size", pageable.getPageSize()),
                "owner-response-searchByBirthday",
                Page.class
        );
    }

    public Page<OwnerDto> sendGetAllSortedByNameRequest(Pageable pageable) {
        return sendOwnerRequest(
                "getAllSortedByName",
                Map.of("page", pageable.getPageNumber(), "size", pageable.getPageSize()),
                "owner-response-getAllSortedByName",
                Page.class
        );
    }

    public Page<OwnerDto> sendGetAllSortedByBirthdayRequest(Pageable pageable) {
        return sendOwnerRequest(
                "getAllSortedByBirthday",
                Map.of("page", pageable.getPageNumber(), "size", pageable.getPageSize()),
                "owner-response-getAllSortedByBirthday",
                Page.class
        );
    }

    public Page<OwnerDto> sendSearchWithFiltersRequest(String name, Date startDate, Date endDate, Pageable pageable) {
        return sendOwnerRequest(
                "searchWithFilters",
                Map.of(
                        "name", name,
                        "startDate", startDate,
                        "endDate", endDate,
                        "page", pageable.getPageNumber(),
                        "size", pageable.getPageSize()
                ),
                "owner-response-searchWithFilters",
                Page.class
        );
    }

    @SuppressWarnings("unchecked")
    private <T> T sendOwnerRequest(String operation, Map<String, Object> data, String responseTopic, Class<T> responseType) {
        Map<String, Object> request = Map.of(
                "operation", operation,
                "data", data,
                "responseTopic", responseTopic
        );

        CompletableFuture<T> response = new CompletableFuture<>();
        responseHandler.registerCallback(responseTopic, response);

        kafkaTemplate.send("owner-requests", request);

        try {
            return response.get(RESPONSE_TIMEOUT, TIMEOUT_UNIT);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get response from owner-service", e);
        }
    }
}