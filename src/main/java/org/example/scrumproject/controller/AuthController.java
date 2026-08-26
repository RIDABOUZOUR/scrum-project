package org.example.scrumproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.auth.AuthResponse;
import org.example.scrumproject.dto.auth.LoginRequest;
import org.example.scrumproject.dto.auth.RegisterRequest;
import org.example.scrumproject.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }
}
