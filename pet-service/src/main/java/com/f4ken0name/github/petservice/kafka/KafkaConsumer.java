package com.f4ken0name.github.petservice.kafka;

import com.f4ken0name.github.petservice.dto.PetDto;
import com.f4ken0name.github.petservice.services.PetOwnershipService;
import com.f4ken0name.github.petservice.services.PetService;
import com.f4ken0name.github.petservice.utils.PetsColor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaConsumer {
    private final PetService petService;
    private final PetOwnershipService petOwnershipService;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaResponseHandler responseHandler;

    @KafkaListener(topics = "pets-requests")
    public void handleRequest(Map<String, Object> request) {
        String operation = (String) request.get("operation");
        String correlationId = (String) request.get("correlationId");
        Map<String, Object> data = (Map<String, Object>) request.get("data");
        boolean isPage = request.containsKey("isPage") && (Boolean) request.get("isPage");

        try {
            Object result = processOperation(operation, data, isPage);
            responseHandler.complete(correlationId, result);
        } catch (Exception e) {
            log.error("Error processing request: {}", correlationId, e);
            responseHandler.completeExceptionally(correlationId, e);
        }
    }

    private Object processOperation(String operation, Map<String, Object> data, boolean isPage) {
        return switch (operation) {
            case "getAll" -> petService.getAllPets(getPageable(data));
            case "getById" -> petService.getPetById(((Number) data.get("id")).longValue());
            case "create" -> {
                PetDto petDto = convertMapToPetDto((Map<String, Object>) data.get("pet"));
                yield petService.createPet(petDto, ((Number) data.get("ownerId")).longValue());
            }
            case "update" -> {
                PetDto petDto = convertMapToPetDto((Map<String, Object>) data.get("pet"));
                yield petService.updatePet(
                        ((Number) data.get("id")).longValue(),
                        petDto,
                        ((Number) data.get("ownerId")).longValue()
                );
            }
            case "delete" -> {
                petService.deletePet(
                        ((Number) data.get("id")).longValue(),
                        ((Number) data.get("ownerId")).longValue()
                );
                yield null;
            }
            case "addFriend" -> {
                petService.addFriend(
                        ((Number) data.get("petId")).longValue(),
                        ((Number) data.get("friendId")).longValue(),
                        ((Number) data.get("ownerId")).longValue()
                );
                yield null;
            }
            case "removeFriend" -> {
                petService.removeFriend(
                        ((Number) data.get("petId")).longValue(),
                        ((Number) data.get("friendId")).longValue(),
                        ((Number) data.get("ownerId")).longValue()
                );
                yield null;
            }
            case "updateFriends" -> {
                petService.updateFriends(
                        ((Number) data.get("petId")).longValue(),
                        (Set<Long>) data.get("friendIds"),
                        ((Number) data.get("ownerId")).longValue()
                );
                yield null;
            }
            case "searchByName" -> petService.searchByName(
                    (String) data.get("name"),
                    getPageable(data)
            );
            case "searchByColor" -> petService.searchByColor(
                    PetsColor.valueOf((String) data.get("color")),
                    getPageable(data)
            );
            case "searchByBreed" -> petService.searchByBreed(
                    (String) data.get("breed"),
                    getPageable(data)
            );
            case "searchByOwner" -> petService.searchByOwnerId(
                    ((Number) data.get("ownerId")).longValue(),
                    getPageable(data)
            );
            case "searchByBirthDay" -> petService.searchByBirthday(
                    (Date) data.get("startDate"),
                    (Date) data.get("endDate"),
                    getPageable(data)
            );
            case "sortByName" -> petService.getAllSortedByName(getPageable(data));
            case "sortByBirthday" -> petService.getAllSortedByBirthday(getPageable(data));
            case "searchWithFilters" -> petService.searchWithFilters(
                    (String) data.get("name"),
                    (List<PetsColor>) data.get("colors"),
                    (List<String>) data.get("breeds"),
                    (Date) data.get("startDate"),
                    (Date) data.get("endDate"),
                    getPageable(data)
            );
            case "checkOwnership" -> petOwnershipService.checkOwnership(
                    ((Number) data.get("petId")).longValue(),
                    ((Number) data.get("ownerId")).longValue()
            );
            default -> throw new UnsupportedOperationException("Unknown operation: " + operation);
        };
    }

    private Pageable getPageable(Map<String, Object> data) {
        int page = ((Number) data.get("page")).intValue();
        int size = ((Number) data.get("size")).intValue();
        return PageRequest.of(page, size);
    }

    private PetDto convertMapToPetDto(Map<String, Object> petMap) {
        return new PetDto(
                ((Number) petMap.get("id")).longValue(),
                (String) petMap.get("name"),
                (Date) petMap.get("birthday"),
                (String) petMap.get("breed"),
                (PetsColor) petMap.get("color"),
                ((Number) petMap.get("ownerId")).longValue(),
                (Set<Long>) petMap.get("friendsIds")
        );
    }
}