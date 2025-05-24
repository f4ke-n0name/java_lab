package com.f4ken0name.github.webgateway.services;

import com.f4ken0name.github.webgateway.models.Role;
import com.f4ken0name.github.webgateway.models.User;
import com.f4ken0name.github.webgateway.services.PetMessagingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PetSecurityService {
    private final PetMessagingService petMessagingService;

    public boolean isOwner(Long petId, User user) {
        if (user.getRole() == Role.ROLE_ADMIN) {
            return true;
        }
        return petMessagingService.checkOwnership(petId, user.getExternalOwnerId());
    }
}