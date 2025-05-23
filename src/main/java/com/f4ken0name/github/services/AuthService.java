package com.f4ken0name.github.services;

import com.f4ken0name.github.dto.AuthRequest;
import com.f4ken0name.github.dto.AuthResponse;
import com.f4ken0name.github.dto.RegisterRequest;
import com.f4ken0name.github.models.Owner;
import com.f4ken0name.github.models.User;
import com.f4ken0name.github.models.Role;
import com.f4ken0name.github.repositories.OwnerRepository;
import com.f4ken0name.github.repositories.UserRepository;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Builder
public class AuthService {
    private final UserRepository userRepository;
    private final OwnerRepository ownerRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        // 1. Проверяем, нет ли уже пользователя с таким username
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        Owner owner = Owner.builder()
                .name(request.name())
                .birthday(request.birthday())
                .build();
        Owner savedOwner = ownerRepository.save(owner);

        User user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.ROLE_USER)
                .owner(savedOwner)
                .build();
        User savedUser = userRepository.save(user);

        savedOwner.setUser(savedUser);
        ownerRepository.save(savedOwner);

        String jwtToken = jwtService.generateToken(savedUser);
        return new AuthResponse(jwtToken);
    }

    public AuthResponse authenticate(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        var user = userRepository.findByUsername(request.username())
                .orElseThrow();

        var jwtToken = jwtService.generateToken(user);
        return new AuthResponse(jwtToken);
    }
}