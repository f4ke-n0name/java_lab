package com.f4ken0name.github.webgateway.services;

import com.f4ken0name.github.webgateway.dto.PetDto;
import com.f4ken0name.github.webgateway.kafka.KafkaResponseHandler;
import com.f4ken0name.github.webgateway.utils.PetsColor;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class PetMessagingService {
    private static final long RESPONSE_TIMEOUT_SECONDS = 5;

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaResponseHandler responseHandler;
    private final ObjectMapper objectMapper;
    private <T> T sendPetRequest(String operation, Map<String, Object> data, Class<T> responseType) {
        return sendRequest(operation, data, responseType, false);
    }

    private Page<PetDto> sendPageRequest(String operation, Map<String, Object> data) {
        return sendRequest(operation, data, Page.class, true);
    }

    @SuppressWarnings("unchecked")
    private <T> T sendRequest(String operation, Map<String, Object> data,
                              Class<T> responseType, boolean isPage) {
        String correlationId = "pet-" + UUID.randomUUID();
        Map<String, Object> request = Map.of(
                "operation", operation,
                "data", data,
                "correlationId", correlationId,
                "isPage", isPage  // Флаг для обработки Page
        );

        CompletableFuture<T> response = new CompletableFuture<>();
        responseHandler.registerCallback(correlationId, response);

        kafkaTemplate.send("pets-requests", request);

        try {
            return response.get(RESPONSE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (Exception e) {
            responseHandler.removeCallback(correlationId);
            throw new RuntimeException("Operation failed: " + operation, e);
        }
    }
    public Page<PetDto> sendGetAllPetsRequest(Pageable pageable) {
        return sendPageRequest(
                "getAll",
                Map.of(
                        "page", pageable.getPageNumber(),
                        "size", pageable.getPageSize()
                )
        );
    }
    public PetDto sendGetPetByIdRequest(Long id) {
        return sendPetRequest("getById", Map.of("id", id), PetDto.class);
    }
    public PetDto sendCreatePetRequest(PetDto petDto, Long ownerId) {
        return sendPetRequest(
                "create",
                Map.of(
                        "pet", convertPetDtoToMap(petDto),
                        "ownerId", ownerId
                ),
                PetDto.class
        );
    }
    public PetDto sendUpdatePetRequest(PetDto petDto, Long ownerId) {
        return sendPetRequest(
                "update",
                Map.of(
                        "pet", convertPetDtoToMap(petDto),
                        "ownerId", ownerId
                ),
                PetDto.class
        );
    }

    public void sendDeletePetRequest(Long id) {
        sendPetRequest("delete", Map.of("id", id), Void.class);
    }

    public void sendAddFriendRequest(Long petId, Long friendId) {
        sendPetRequest(
                "addFriend",
                Map.of(
                        "petId", petId,
                        "friendId", friendId
                ),
                Void.class
        );
    }
    public void sendRemoveFriendRequest(Long petId, Long friendId) {
        sendPetRequest(
                "removeFriend",
                Map.of(
                        "petId", petId,
                        "friendId", friendId
                ),
                Void.class
        );
    }
    public void sendUpdateFriendsRequest(Long petId, List<Long> friendIds) {
        sendPetRequest(
                "updateFriends",
                Map.of(
                        "petId", petId,
                        "friendIds", friendIds
                ),
                Void.class
        );
    }
    public Page<PetDto> sendSearchByNameRequest(String name, Pageable pageable) {
        return sendPageRequest(
                "searchByName",
                Map.of(
                        "name", name,
                        "page", pageable.getPageNumber(),
                        "size", pageable.getPageSize()
                )
        );
    }
    public Page<PetDto> sendSearchByColorRequest(PetsColor color, Pageable pageable) {
        return sendPageRequest(
                "searchByColor",
                Map.of(
                        "color", color.name(),
                        "page", pageable.getPageNumber(),
                        "size", pageable.getPageSize()
                )
        );
    }
    public Page<PetDto> sendSearchByBreedRequest(String breed, Pageable pageable) {
        return sendPageRequest(
                "searchByBreed",
                Map.of(
                        "breed", breed,
                        "page", pageable.getPageNumber(),
                        "size", pageable.getPageSize()
                )
        );
    }
    public Page<PetDto> sendSearchByOwnerRequest(Long ownerId, Pageable pageable) {
        return sendPageRequest(
                "searchByOwner",
                Map.of(
                        "ownerId", ownerId,
                        "page", pageable.getPageNumber(),
                        "size", pageable.getPageSize()
                )
        );
    }
    public Page<PetDto> sendSearchByFriendsRequest(List<Long> friends, Pageable pageable) {
        return sendPageRequest(
                "searchByFriends",
                Map.of(
                        "friends", friends,
                        "page", pageable.getPageNumber(),
                        "size", pageable.getPageSize()
                )
        );
    }
    public Page<PetDto> sendSortByNameRequest(Pageable pageable) {
        return sendPageRequest(
                "sortByName",
                Map.of(
                        "page", pageable.getPageNumber(),
                        "size", pageable.getPageSize()
                )
        );
    }

    public Page<PetDto> sendSortByBirthdayRequest(Pageable pageable) {
        return sendPageRequest(
                "sortByBirthday",
                Map.of(
                        "page", pageable.getPageNumber(),
                        "size", pageable.getPageSize()
                )
        );
    }

    public Page<PetDto> sendSearchWithFiltersRequest(
            String name,
            List<PetsColor> colors,
            List<String> breeds,
            Date startDate,
            Date endDate,
            Pageable pageable) {
        return sendPageRequest(
                "searchWithFilters",
                Map.of(
                        "name", name,
                        "colors", colors != null ? colors.stream().map(Enum::name).toList() : null,
                        "breeds", breeds,
                        "startDate", startDate != null ? startDate.getTime() : null,
                        "endDate", endDate != null ? endDate.getTime() : null,
                        "page", pageable.getPageNumber(),
                        "size", pageable.getPageSize()
                )
        );
    }

    private Map<String, Object> convertPetDtoToMap(PetDto petDto) {
        return objectMapper.convertValue(petDto, new TypeReference<Map<String, Object>>() {});
    }

    public boolean checkOwnership(Long petId, Long ownerId) {
        String correlationId = "ownership-check-" + UUID.randomUUID();
        Map<String, Object> request = Map.of(
                "operation", "checkOwnership",
                "petId", petId,
                "ownerId", ownerId,
                "correlationId", correlationId
        );

        CompletableFuture<Boolean> response = new CompletableFuture<>();
        responseHandler.registerCallback(correlationId, response, 3000);

        try {
            kafkaTemplate.send("pets-requests", request);
            return response.join();
        } catch (Exception e) {
            responseHandler.completeExceptionally(correlationId, e);
            throw new RuntimeException("Ownership check failed", e);
        }
    }
}