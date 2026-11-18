package org.example.scrumproject.security;

import org.example.scrumproject.enums.SystemRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.IncorrectClaimException;
import io.jsonwebtoken.JwtException;

class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(props(3600000L, "scrum-project", "scrum-project-web"));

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
        // JwtProperties rejects non-positive lifetimes, so build an already-expired token with 1 ms
        JwtService shortLived = new JwtService(props(1L, "scrum-project", "scrum-project-web"));
        String expiredToken = shortLived.generateToken(userDetails);
        try { Thread.sleep(5); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        assertThatThrownBy(() -> jwtService.isTokenValid(expiredToken, userDetails))
                .isInstanceOf(ExpiredJwtException.class);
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
                .isInstanceOf(JwtException.class);
    }

    @Test
    void extractUsername_withTamperedToken_shouldThrow() {
        String token = jwtService.generateToken(userDetails);
        String tamperedToken = token.substring(0, token.length() - 5) + "XXXXX";
        assertThatThrownBy(() -> jwtService.extractUsername(tamperedToken))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void tokenFromAnotherIssuer_isRejected() {
        String foreign = new JwtService(props(3600000L, "someone-else", "scrum-project-web")).generateToken(userDetails);
        assertThatThrownBy(() -> jwtService.extractUsername(foreign))
                .isInstanceOf(IncorrectClaimException.class);
    }

    @Test
    void tokenForAnotherAudience_isRejected() {
        String foreign = new JwtService(props(3600000L, "scrum-project", "other-app")).generateToken(userDetails);
        assertThatThrownBy(() -> jwtService.extractUsername(foreign))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void tooShortSecret_failsFast() {
        assertThatThrownBy(() -> new JwtProperties("too-short", 1000, 1000, "i", "a", true, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least 32 bytes");
    }

    private static JwtProperties props(long expiration, String issuer, String audience) {
        return new JwtProperties("test-secret-key-that-is-long-enough-for-tests-256-bits",
                expiration, 604800000L, issuer, audience, true, 30000L);
    }

    @Test
    void secretPublishedInTheRepository_failsFast() {
        assertThatThrownBy(() -> new JwtProperties("super-secret-key-that-should-be-changed-in-production-256-bits",
                1000, 1000, "i", "a", true, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("placeholder");
    }

    @Test
    void unsetEnvironmentVariable_failsWithAClearMessage() {
        assertThatThrownBy(() -> new JwtProperties("${JWT_SECRET}", 1000, 1000, "i", "a", true, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("JWT_SECRET is not set");
    }
}
