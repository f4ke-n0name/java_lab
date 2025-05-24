package com.f4ken0name.github.petservice.services;

import com.f4ken0name.github.petservice.repositories.PetRepository;
import org.springframework.stereotype.Service;

@Service
public class PetOwnershipService {
    private PetRepository petRepository;
    public boolean checkOwnership(Long petId, Long ownerId) {
        return petRepository.findByIdAndOwnerId(petId, ownerId).isPresent();
    }
}