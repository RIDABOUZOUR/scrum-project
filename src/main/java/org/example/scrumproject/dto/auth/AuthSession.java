package org.example.scrumproject.dto.auth;

/**
 * Result of login / register / refresh: the JSON body for the client, plus the raw refresh token
 * that the controller puts in an HttpOnly cookie (it never appears in a response body).
 */
public record AuthSession(AuthResponse response, String refreshToken) {
}
