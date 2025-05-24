package com.f4ken0name.github.webgateway.controller;

import com.f4ken0name.github.webgateway.dto.OwnerDtoPut;
import com.f4ken0name.github.webgateway.dto.PetDto;
import com.f4ken0name.github.webgateway.models.User;
import com.f4ken0name.github.webgateway.services.PetMessagingService;
import com.f4ken0name.github.webgateway.services.PetSecurityService;
import com.f4ken0name.github.webgateway.utils.PetsColor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/pets")
@RequiredArgsConstructor
public class PetController {
    private final PetMessagingService petMessagingService;
    private final PetSecurityService petSecurityService;

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping
    public ResponseEntity<Page<PetDto>> getAllPets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petMessagingService.sendGetAllPetsRequest(pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @PostMapping
    public ResponseEntity<PetDto> addPet(
            @RequestBody PetDto petDto,
            @RequestAttribute Long userId) {
        PetDto createdPet = petMessagingService.sendCreatePetRequest(petDto, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPet);
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/{id}")
    public ResponseEntity<PetDto> getPet(@PathVariable long id) {
        return ResponseEntity.ok(petMessagingService.sendGetPetByIdRequest(id));
    }

    @PreAuthorize("@petSecurityService.isOwner(#id, #userId) or hasRole('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<PetDto> updatePet(
            @PathVariable long id,
            @RequestBody PetDto petDto,
            @RequestAttribute Long userId) {
        PetDto requestDto = new PetDto(
                id,
                petDto.name(),
                petDto.birthday(),
                petDto.breed(),
                petDto.color(),
                petDto.owner_id(),
                petDto.friendsIds()
        );

        return ResponseEntity.ok(petMessagingService.sendUpdatePetRequest(requestDto, userId));
    }

    @PreAuthorize("@petSecurityService.isOwner(#id, #userId) or hasRole('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePet(@PathVariable long id,
                                          @RequestAttribute Long userId) {
        petMessagingService.sendDeletePetRequest(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("@petSecurityService.isOwner(#id, #userId) or hasRole('ROLE_ADMIN')")
    @PostMapping("/{id}/add_friend")
    public ResponseEntity<Void> addFriend(
            @PathVariable long id,
            @RequestParam long friendId,
            @RequestAttribute Long userId) {
        petMessagingService.sendAddFriendRequest(id, friendId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("@petSecurityService.isOwner(#id, #userId) or hasRole('ROLE_ADMIN')")
    @DeleteMapping("/{id}/delete_friend")
    public ResponseEntity<Void> deleteFriend(
            @PathVariable long id,
            @RequestParam long friendId,
            @RequestAttribute Long userId) {
        petMessagingService.sendRemoveFriendRequest(id, friendId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("@petSecurityService.isOwner(#id, #userId) or hasRole('ROLE_ADMIN')")
    @PutMapping("/{id}/update_friends")
    public ResponseEntity<Void> updateFriends(
            @PathVariable long id,
            @RequestBody List<Long> friendIds,
            @RequestAttribute Long userId) {
        petMessagingService.sendUpdateFriendsRequest(id, friendIds);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_by_name")
    public ResponseEntity<Page<PetDto>> searchByName(
            @RequestParam(name = "name") String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petMessagingService.sendSearchByNameRequest(name, pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_by_owner")
    public ResponseEntity<Page<PetDto>> searchByOwner(
            @RequestParam(name = "ownerId") Long ownerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petMessagingService.sendSearchByOwnerRequest(ownerId, pageable));
    }
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_by_color")
    public ResponseEntity<Page<PetDto>> searchByColor(
            @RequestParam(name = "color") PetsColor color,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petMessagingService.sendSearchByColorRequest(color, pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_by_breed")
    public ResponseEntity<Page<PetDto>> searchByBreed(
            @RequestParam(name = "breed") String breed,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petMessagingService.sendSearchByBreedRequest(breed, pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_by_friends")
    public ResponseEntity<Page<PetDto>> searchByFriends(
            @RequestParam(name = "friends") List<Long> friends,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petMessagingService.sendSearchByFriendsRequest(friends, pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/sorted_by_name")
    public ResponseEntity<Page<PetDto>> sortByName(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petMessagingService.sendSortByNameRequest(pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/sorted_by_birthday")
    public ResponseEntity<Page<PetDto>> sortByBirthday(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petMessagingService.sendSortByBirthdayRequest(pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_with_filters")
    public ResponseEntity<Page<PetDto>> searchWithFilters(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "colors", required = false) List<PetsColor> colors,
            @RequestParam(name = "breeds", required = false) List<String> breeds,
            @RequestParam(name = "startDate", required = false) Date startDate,
            @RequestParam(name = "endDate", required = false) Date endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(
                petMessagingService.sendSearchWithFiltersRequest(name, colors, breeds, startDate, endDate, pageable)
        );
    }
}