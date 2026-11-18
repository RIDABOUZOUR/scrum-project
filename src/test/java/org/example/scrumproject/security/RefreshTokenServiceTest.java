package org.example.scrumproject.security;

import org.example.scrumproject.entity.RefreshToken;
import org.example.scrumproject.entity.User;
import org.example.scrumproject.repository.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    private static final String RAW = "raw-token";

    @Mock private RefreshTokenRepository repository;

    private RefreshTokenService service;
    private User user;

    @BeforeEach
    void setUp() {
        JwtProperties props = new JwtProperties("test-secret-key-that-is-long-enough-for-tests-256-bits",
                900_000L, 604_800_000L, "iss", "aud", true, 30_000L);
        service = new RefreshTokenService(repository, props);
        user = User.builder().id(1L).username("dora").build();
    }

    @Test
    void rotate_validToken_revokesItAndIssuesANewOne() {
        RefreshToken token = stored(false, null);
        when(repository.findByTokenHash(RefreshTokenService.hash(RAW))).thenReturn(Optional.of(token));

        RefreshTokenService.IssuedToken issued = service.rotate(RAW);

        assertThat(issued.rawToken()).isNotBlank().isNotEqualTo(RAW);
        assertThat(token.isRevoked()).isTrue();
        assertThat(token.getRotatedAt()).isNotNull();
        verify(repository).save(any(RefreshToken.class));
    }

    @Test
    void rotate_reuseWithinGracePeriod_isAcceptedWithoutRevokingEverything() {
        when(repository.findByTokenHash(any())).thenReturn(Optional.of(stored(true, Instant.now().minusSeconds(5))));

        assertThat(service.rotate(RAW).rawToken()).isNotBlank();
        verify(repository, never()).revokeAllForUser(any());
    }

    @Test
    void rotate_reuseAfterGracePeriod_revokesAllSessions() {
        when(repository.findByTokenHash(any())).thenReturn(Optional.of(stored(true, Instant.now().minusSeconds(60))));

        assertThatThrownBy(() -> service.rotate(RAW)).isInstanceOf(BadCredentialsException.class);
        verify(repository).revokeAllForUser(1L);
    }

    @Test
    void rotate_tokenRevokedByLogout_isRejectedWithoutRevokingEverything() {
        when(repository.findByTokenHash(any())).thenReturn(Optional.of(stored(true, null)));

        assertThatThrownBy(() -> service.rotate(RAW)).isInstanceOf(BadCredentialsException.class);
        verify(repository, never()).revokeAllForUser(any());
    }

    @Test
    void rotate_expiredToken_isRejected() {
        RefreshToken token = stored(false, null);
        token.setExpiresAt(Instant.now().minusSeconds(1));
        when(repository.findByTokenHash(any())).thenReturn(Optional.of(token));

        assertThatThrownBy(() -> service.rotate(RAW)).isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void issue_storesOnlyTheHash() {
        RefreshTokenService.IssuedToken issued = service.issue(user);

        verify(repository).save(argThat(t ->
                t.getTokenHash().equals(RefreshTokenService.hash(issued.rawToken()))
                        && !t.getTokenHash().equals(issued.rawToken())));
    }

    private RefreshToken stored(boolean revoked, Instant rotatedAt) {
        return RefreshToken.builder()
                .tokenHash(RefreshTokenService.hash(RAW))
                .user(user)
                .createdAt(Instant.now().minusSeconds(120))
                .expiresAt(Instant.now().plusSeconds(3600))
                .revoked(revoked)
                .rotatedAt(rotatedAt)
                .build();
    }
}
