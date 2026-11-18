package org.example.scrumproject.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private String token;
    private String type;
    private Long userId;
    private String username;
    private String email;
    private java.util.List<String> roles;
    /** Access-token lifetime in seconds. */
    private long expiresIn;

    public static AuthResponse of(String token, Long userId, String username, String email, java.util.List<String> roles) {
        return of(token, userId, username, email, roles, 0);
    }

    public static AuthResponse of(String token, Long userId, String username, String email,
                                  java.util.List<String> roles, long expiresIn) {
        return AuthResponse.builder()
                .expiresIn(expiresIn)
                .token(token)
                .type("Bearer")
                .userId(userId)
                .username(username)
                .email(email)
                .roles(roles)
                .build();
    }
}
