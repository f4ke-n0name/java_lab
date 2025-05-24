package com.f4ken0name.github.webgateway.controller;


import com.f4ken0name.github.webgateway.dto.AuthRequest;
import com.f4ken0name.github.webgateway.dto.AuthResponse;
import com.f4ken0name.github.webgateway.dto.RegisterRequest;
import com.f4ken0name.github.webgateway.services.AuthService;
import com.f4ken0name.github.webgateway.services.TokenBlacklist;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthorizeController {

    private final AuthService authService;
    private final TokenBlacklist tokenBlacklist;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> authenticate(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.authenticate(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            tokenBlacklist.addToBlacklist(token);
        }
        return ResponseEntity.ok().build();
    }
}