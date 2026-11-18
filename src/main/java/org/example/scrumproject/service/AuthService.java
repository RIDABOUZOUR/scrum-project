package org.example.scrumproject.service;

import org.example.scrumproject.dto.auth.AuthSession;
import org.example.scrumproject.dto.auth.LoginRequest;
import org.example.scrumproject.dto.auth.RegisterRequest;

public interface AuthService {
    AuthSession login(LoginRequest request);
    AuthSession register(RegisterRequest request);

    /** Rotates the refresh token and issues a new access token. */
    AuthSession refresh(String rawRefreshToken);

    /** Revokes the refresh token (idempotent). */
    void logout(String rawRefreshToken);
}
