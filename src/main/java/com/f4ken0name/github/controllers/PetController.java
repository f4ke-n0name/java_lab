package com.f4ken0name.github.controllers;

import com.f4ken0name.github.dto.PetDto;
import com.f4ken0name.github.services.PetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
public class PetController {
    @Autowired
    private PetService petService;

    @GetMapping("/pets")
    public ResponseEntity<Page<PetDto>> getAllPets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petService.getAllPets(pageable));
    }
    @PostMapping("/pets")
    public ResponseEntity<PetDto> addPet(@RequestBody PetDto petDto) {
        PetDto createdPet = petService.addPet(petDto);
        return ResponseEntity.ok(createdPet);
    }
    @GetMapping("/pets/{id}")
    public ResponseEntity<PetDto> getPet(@PathVariable long id) {
        return ResponseEntity.ok(petService.searchPetById(id));
    }
    @PutMapping("/pets/{id}")
    public ResponseEntity<PetDto> updatePet(@PathVariable long id, @RequestBody PetDto petDto) {
        PetDto updatedPet = petService.updatePet(id, petDto);
        return ResponseEntity.ok(updatedPet);
    }
    @DeleteMapping("/pets/{id}")
    public ResponseEntity<Void> deletePet(@PathVariable long id) {
        petService.deletePet(id);
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/pets/{id}/add_friend")
    public ResponseEntity<Void> addFriend(@PathVariable long id, @RequestParam long friendId) {
        petService.addFriend(id, friendId);
        return ResponseEntity.noContent().build();
    }
    @DeleteMapping("/pets/{id}/delete_friend")
    public ResponseEntity<Void> deleteFriend(@PathVariable long id, @RequestParam long friendId) {
        petService.removeFriend(id, friendId);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/pets/{id}/update_friends")
    public ResponseEntity<Void> updateFriend(@PathVariable long id, @RequestBody List<Long> friendIds) {
        petService.updateFriends(id, friendIds);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/pets/search_by_name")
    public ResponseEntity<Page<PetDto>> searchByName(
            @RequestParam(name = "name" , required = true) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        if (name == null || name.trim().isEmpty()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petService.searchByName(name, pageable));
    }
    @GetMapping("/pets/search_by_birthday")
    public ResponseEntity<Page<PetDto>> searchByBirthday(
            @RequestParam(name = "startDay") Date startDay,
            @RequestParam(name = "endDay") Date endDay,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(petService.searchByBirthday(startDay, endDay, pageable));
    }
//    @GetMapping("/pets/search_by_owner")
//    public ResponseEntity<<PetDto>> searchByOwner(
//            @RequestParam(name = "ownerId") Long id,
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "5") int size
//    )
}
