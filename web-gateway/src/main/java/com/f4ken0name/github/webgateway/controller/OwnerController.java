package com.f4ken0name.github.webgateway.controller;

import com.f4ken0name.github.webgateway.dto.OwnerDto;
import com.f4ken0name.github.webgateway.dto.OwnerDtoPut;
import com.f4ken0name.github.webgateway.services.OwnerMessagingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/owners")
@RequiredArgsConstructor
public class OwnerController {
    private final OwnerMessagingService ownerMessagingService;

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping
    public ResponseEntity<Page<OwnerDto>> getAllOwners(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ownerMessagingService.sendGetAllOwnersRequest(pageable));
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<OwnerDto> addOwner(@RequestBody OwnerDtoPut ownerDto) {
        OwnerDto createdOwner = ownerMessagingService.sendCreateOwnerRequest(ownerDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOwner);
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/{id}")
    public ResponseEntity<OwnerDto> getOwnerById(@PathVariable Long id) {
        return ResponseEntity.ok(ownerMessagingService.sendGetOwnerByIdRequest(id));
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<OwnerDto> updateOwner(
            @PathVariable Long id,
            @RequestBody OwnerDtoPut updatedOwnerDto) {
        OwnerDtoPut requestDto = new OwnerDtoPut(
                id,
                updatedOwnerDto.name(),
                updatedOwnerDto.birthday(),
                updatedOwnerDto.pets()
        );

        return ResponseEntity.ok(ownerMessagingService.sendUpdateOwnerRequest(requestDto));
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOwner(@PathVariable Long id) {
        ownerMessagingService.sendDeleteOwnerRequest(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_by_name")
    public ResponseEntity<Page<OwnerDto>> searchByName(
            @RequestParam(name = "name") String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ownerMessagingService.sendSearchByNameRequest(name, pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/birthday")
    public ResponseEntity<Page<OwnerDto>> searchByBirthday(
            @RequestParam(name = "startDate", required = false) Date startDate,
            @RequestParam(name = "endDate", required = false) Date endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ownerMessagingService.sendSearchByBirthdayRequest(startDate, endDate, pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/sorted_by_name")
    public ResponseEntity<Page<OwnerDto>> getAllSortedByName(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ownerMessagingService.sendGetAllSortedByNameRequest(pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/sorted_by_birthday")
    public ResponseEntity<Page<OwnerDto>> getAllSortedByBirthday(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ownerMessagingService.sendGetAllSortedByBirthdayRequest(pageable));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_with_filters")
    public ResponseEntity<Page<OwnerDto>> searchWithFilters(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "startDate", required = false) Date startDate,
            @RequestParam(name = "endDate", required = false) Date endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ownerMessagingService.sendSearchWithFiltersRequest(name, startDate, endDate, pageable));
    }
}