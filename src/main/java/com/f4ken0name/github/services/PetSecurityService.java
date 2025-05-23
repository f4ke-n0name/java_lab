package com.f4ken0name.github.services;

import com.f4ken0name.github.exceptions.PetNotFoundException;
import com.f4ken0name.github.models.Pet;
import com.f4ken0name.github.models.Role;
import com.f4ken0name.github.models.User;
import com.f4ken0name.github.repositories.PetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PetSecurityService {
    private final PetRepository petRepository;

    public boolean isOwner(Long petId, User user) {
        if (user.getRole() == Role.ROLE_ADMIN) {
            return true;
        }

        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new PetNotFoundException(petId));

        return pet.getOwner() != null &&
                pet.getOwner().getId().equals(user.getOwner().getId());
    }
}