package com.f4ken0name.github.petservice.dto;

public record OwnershipCheckRequest(Long petId, Long ownerId) {
}