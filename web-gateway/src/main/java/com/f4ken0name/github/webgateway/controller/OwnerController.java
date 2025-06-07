package com.f4ken0name.github.webgateway.controller;

import com.f4ken0name.OwnerDto;
import com.f4ken0name.OwnerDtoConverter;
import com.f4ken0name.OwnerDtoPut;
import com.f4ken0name.github.webgateway.services.OwnerMessagingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/owners")
@RequiredArgsConstructor
public class OwnerController {
    private final OwnerMessagingService ownerMessagingService;

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping
    public ResponseEntity<List<OwnerDto>> getAllOwners() {
        return ResponseEntity.ok(ownerMessagingService.getAll());
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<OwnerDto> addOwner(@RequestBody OwnerDtoPut ownerDtoPut) {
        OwnerDto dto = OwnerDtoConverter.fromPutToDto(ownerDtoPut);
        OwnerDto createdOwner = ownerMessagingService.save(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOwner);
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/{id}")
    public ResponseEntity<OwnerDto> getOwnerById(@PathVariable Long id) {
        return ResponseEntity.ok(ownerMessagingService.getById(id));
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<OwnerDto> updateOwner(
            @PathVariable Long id,
            @RequestBody OwnerDtoPut updatedOwnerDto) {
        OwnerDto dto = OwnerDtoConverter.fromPutToDto(updatedOwnerDto);
        return ResponseEntity.ok(ownerMessagingService.update(dto));
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOwner(@PathVariable Long id) {
        ownerMessagingService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/search_by_name")
    public ResponseEntity<List<OwnerDto>> searchByName(@RequestParam(name = "name") String name) {
        return ResponseEntity.ok(ownerMessagingService.searchByName(name));
    }

    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
    @GetMapping("/birthday")
    public ResponseEntity<List<OwnerDto>> searchByBirthday(
            @RequestParam(name = "startDate") Date startDate,
            @RequestParam(name = "endDate") Date endDate) {
        return ResponseEntity.ok(ownerMessagingService.searchByBirthday(startDate, endDate));
    }

}
