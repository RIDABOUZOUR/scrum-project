package org.example.scrumproject.service;

import org.example.scrumproject.dto.auth.AuthResponse;
import org.example.scrumproject.dto.auth.LoginRequest;
import org.example.scrumproject.dto.auth.RegisterRequest;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    AuthResponse register(RegisterRequest request);
}
