package org.example.scrumproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.auth.AuthResponse;
import org.example.scrumproject.dto.auth.AuthSession;
import org.example.scrumproject.dto.auth.LoginRequest;
import org.example.scrumproject.dto.auth.RegisterRequest;
import org.example.scrumproject.security.RefreshCookieFactory;
import org.example.scrumproject.service.AuthService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

/**
 * Authentication. The access token (short-lived JWT) is returned in the body; the refresh token
 * is only ever sent as an HttpOnly cookie scoped to {@code /api/auth}, so page scripts cannot read it.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String REFRESH_COOKIE = RefreshCookieFactory.COOKIE_NAME;

    private final AuthService authService;
    private final RefreshCookieFactory cookies;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return withRefreshCookie(authService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return withRefreshCookie(authService.register(request));
    }

    /** Exchanges the refresh cookie for a new access token, rotating the refresh token. */
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        try {
            return withRefreshCookie(authService.refresh(refreshToken));
        } catch (BadCredentialsException e) {
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
                    "Your session has expired, please log in again");
            problem.setTitle("Session expired");
            problem.setProperty("error", "Session expired");
            problem.setProperty("message", problem.getDetail());
            problem.setProperty("timestamp", Instant.now().toString());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .header(HttpHeaders.SET_COOKIE, cookies.clear().toString())
                    .body(problem);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        authService.logout(refreshToken);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookies.clear().toString())
                .build();
    }

    private ResponseEntity<AuthResponse> withRefreshCookie(AuthSession session) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookies.create(session.refreshToken()).toString())
                .body(session.response());
    }
}
