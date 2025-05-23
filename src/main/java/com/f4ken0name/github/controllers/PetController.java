package com.f4ken0name.github.controllers;

import com.f4ken0name.github.dto.PetDto;
import com.f4ken0name.github.services.PetService;
import com.f4ken0name.github.utils.PetsColor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.f4ken0name.github.models.User;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/pets")
public class PetController {

    private final PetService petService;

    @Autowired
    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping
    public ResponseEntity<Page<PetDto>> getAllPets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petService.getAllPets(pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @PostMapping
    public ResponseEntity<PetDto> addPet(
            @RequestBody PetDto petDto,
            @AuthenticationPrincipal User user) {
        Long ownerId = user.getOwner().getId();
        PetDto createdPet = petService.addPet(petDto, ownerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPet);
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/{id}")
    public ResponseEntity<PetDto> getPet(@PathVariable long id) {
        return ResponseEntity.ok(petService.searchPetById(id));
    }

    @PreAuthorize("hasRole('ROLE_ADMIN') or @petSecurityService.isOwner(#id, authentication.principal)")
    @PutMapping("/{id}")
    public ResponseEntity<PetDto> updatePet(
            @PathVariable long id,
            @RequestBody PetDto petDto,
            @AuthenticationPrincipal User user) {
        Long ownerId = user.getOwner().getId();
        PetDto updatedPet = petService.updatePet(id, petDto, ownerId);
        return ResponseEntity.ok(updatedPet);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN') or @petSecurityService.isOwner(#id, authentication.principal)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePet(@PathVariable long id) {
        petService.deletePet(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ROLE_ADMIN') or @petSecurityService.isOwner(#id, authentication.principal)")
    @PostMapping("/{id}/add_friend")
    public ResponseEntity<Void> addFriend(
            @PathVariable long id,
            @RequestParam long friendId) {
        petService.addFriend(id, friendId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ROLE_ADMIN') or @petSecurityService.isOwner(#id, authentication.principal)")
    @DeleteMapping("/{id}/delete_friend")
    public ResponseEntity<Void> deleteFriend(
            @PathVariable long id,
            @RequestParam long friendId) {
        petService.removeFriend(id, friendId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ROLE_ADMIN') or @petSecurityService.isOwner(#id, authentication.principal)")
    @PutMapping("/{id}/update_friends")
    public ResponseEntity<Void> updateFriend(
            @PathVariable long id,
            @RequestBody List<Long> friendIds) {
        petService.updateFriends(id, friendIds);
        return ResponseEntity.noContent().build();
    }

    // Остальные методы поиска остаются без изменений
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_by_name")
    public ResponseEntity<Page<PetDto>> searchByName(
            @RequestParam(name = "name") String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petService.searchByName(name, pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_by_birthday")
    public ResponseEntity<Page<PetDto>> searchByBirthday(
            @RequestParam(name = "startDay") Date startDay,
            @RequestParam(name = "endDay") Date endDay,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petService.searchByBirthday(startDay, endDay, pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_by_owner")
    public ResponseEntity<Page<PetDto>> searchByOwner(
            @RequestParam(name = "ownerId") Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petService.searchByOwnerId(id, pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_by_color")
    public ResponseEntity<Page<PetDto>> searchByColor(
            @RequestParam(name = "color") PetsColor color,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petService.searchByColor(color, pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_by_breed")
    public ResponseEntity<Page<PetDto>> searchByBreed(
            @RequestParam(name = "breed") String breed,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petService.searchByBreed(breed, pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_by_friends")
    public ResponseEntity<Page<PetDto>> searchByFriends(
            @RequestParam(name = "friends") List<Long> friends,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petService.searchByFriends(friends, pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/sorted_by_name")
    public ResponseEntity<Page<PetDto>> sortByName(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petService.getAllSortedByName(pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/sorted_by_birthday")
    public ResponseEntity<Page<PetDto>> sortByBirthday(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petService.getAllSortedByBirthday(pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_with_filters")
    public ResponseEntity<Page<PetDto>> searchWithFilters(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "colors", required = false) List<PetsColor> color,
            @RequestParam(name = "breeds", required = false) List<String> breeds,
            @RequestParam(name = "startDate", required = false) Date startDate,
            @RequestParam(name = "endDate", required = false) Date endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petService.searchByFilters(name, color, breeds, startDate, endDate, pageable));
    }
}