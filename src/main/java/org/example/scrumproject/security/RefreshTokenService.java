package org.example.scrumproject.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.scrumproject.entity.RefreshToken;
import org.example.scrumproject.entity.User;
import org.example.scrumproject.repository.RefreshTokenRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Opaque, rotating refresh tokens.
 * <ul>
 *   <li>Each token is 256 random bits; only its SHA-256 hash is stored.</li>
 *   <li>Every refresh revokes the presented token and issues a new one (rotation).</li>
 *   <li>Presenting a token that was already rotated means it was stolen or replayed:
 *       every session of that user is revoked. Exception: a reuse within a few seconds of the rotation
 *       (two tabs refreshing together) just gets a new token. A token revoked by logout or password
 *       change is rejected.</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final RefreshTokenRepository repository;
    private final JwtProperties properties;

    /** A freshly issued raw token (to send to the client) and the user it belongs to. */
    public record IssuedToken(String rawToken, User user) {}

    @Transactional
    public IssuedToken issue(User user) {
        String raw = generateRawToken();
        Instant now = Instant.now();
        repository.save(RefreshToken.builder()
                .tokenHash(hash(raw))
                .user(user)
                .createdAt(now)
                .expiresAt(now.plusMillis(properties.refreshExpiration()))
                .revoked(false)
                .build());
        return new IssuedToken(raw, user);
    }

    /**
     * Validates {@code rawToken}, revokes it and issues a replacement.
     * {@code noRollbackFor}: when reuse is detected, the revocation of every session must be committed
     * even though the caller receives an error.
     *
     * @throws BadCredentialsException if the token is unknown, expired or already used
     */
    @Transactional(noRollbackFor = BadCredentialsException.class)
    public IssuedToken rotate(String rawToken) {
        RefreshToken current = find(rawToken);
        if (current.isRevoked()) {
            Instant rotatedAt = current.getRotatedAt();
            if (rotatedAt == null) {
                // Revoked by logout or password change
                throw new BadCredentialsException("Refresh token revoked");
            }
            if (rotatedAt.plusMillis(properties.refreshReuseGrace()).isAfter(Instant.now())) {
                // Concurrent refresh from another tab within the grace period: benign
                return issue(current.getUser());
            }
            log.warn("Refresh token reuse detected for user '{}'; revoking all sessions", current.getUser().getUsername());
            repository.revokeAllForUser(current.getUser().getId());
            throw new BadCredentialsException("Refresh token already used");
        }
        if (current.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh token expired");
        }
        current.setRevoked(true);
        current.setRotatedAt(Instant.now());
        return issue(current.getUser());
    }

    /** Revokes the token if it exists; unknown tokens are ignored (logout must be idempotent). */
    @Transactional
    public void revoke(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }
        repository.findByTokenHash(hash(rawToken)).ifPresent(t -> t.setRevoked(true));
    }

    /** Logs the user out everywhere, e.g. after a password change. */
    @Transactional
    public void revokeAllForUser(Long userId) {
        repository.revokeAllForUser(userId);
    }

    /** Purges expired tokens once a day. */
    @Scheduled(cron = "${jwt.refresh-cleanup-cron:0 30 3 * * *}")
    @Transactional
    public void deleteExpiredTokens() {
        int deleted = repository.deleteExpired(Instant.now());
        if (deleted > 0) {
            log.info("Deleted {} expired refresh tokens", deleted);
        }
    }

    private RefreshToken find(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new BadCredentialsException("Missing refresh token");
        }
        return repository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new BadCredentialsException("Unknown refresh token"));
    }

    private static String generateRawToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
