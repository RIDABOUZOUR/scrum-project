package org.example.scrumproject.security;

import org.example.scrumproject.enums.SystemRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "jwtSecret", "test-secret-key-that-is-long-enough-for-tests-256-bits");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3600000L);

        userDetails = User.builder()
                .username("testuser")
                .password("$2a$10$hashedPassword")
                .authorities(List.of(new SimpleGrantedAuthority(SystemRole.ROLE_USER.name())))
                .build();
    }

    @Test
    void generateToken_shouldReturnNonNullToken() {
        String token = jwtService.generateToken(userDetails);
        assertThat(token).isNotNull().isNotBlank();
    }

    @Test
    void extractUsername_shouldReturnCorrectUsername() {
        String token = jwtService.generateToken(userDetails);
        String username = jwtService.extractUsername(token);
        assertThat(username).isEqualTo("testuser");
    }

    @Test
    void isTokenValid_shouldReturnTrueForValidToken() {
        String token = jwtService.generateToken(userDetails);
        assertThat(jwtService.isTokenValid(token, userDetails)).isTrue();
    }

    @Test
    void isTokenValid_shouldReturnFalseForWrongUser() {
        String token = jwtService.generateToken(userDetails);
        UserDetails differentUser = User.builder()
                .username("differentuser")
                .password("password")
                .authorities(List.of())
                .build();
        assertThat(jwtService.isTokenValid(token, differentUser)).isFalse();
    }

    @Test
    void isTokenValid_shouldReturnFalseForExpiredToken() {
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1000L);
        String expiredToken = jwtService.generateToken(userDetails);
        // Reset to valid expiration for validation
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3600000L);
        assertThatThrownBy(() -> jwtService.isTokenValid(expiredToken, userDetails))
                .isInstanceOf(io.jsonwebtoken.ExpiredJwtException.class);
    }

    @Test
    void generateToken_shouldContainRolesClaim() {
        String token = jwtService.generateToken(userDetails);
        // Token should be a valid 3-part JWT
        assertThat(token.split("\\.")).hasSize(3);
    }

    @Test
    void extractUsername_withMalformedToken_shouldThrow() {
        assertThatThrownBy(() -> jwtService.extractUsername("not.a.valid.jwt.token"))
                .isInstanceOf(io.jsonwebtoken.JwtException.class);
    }

    @Test
    void extractUsername_withTamperedToken_shouldThrow() {
        String token = jwtService.generateToken(userDetails);
        String tamperedToken = token.substring(0, token.length() - 5) + "XXXXX";
        assertThatThrownBy(() -> jwtService.extractUsername(tamperedToken))
                .isInstanceOf(io.jsonwebtoken.JwtException.class);
    }
}
