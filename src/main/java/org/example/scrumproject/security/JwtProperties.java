package org.example.scrumproject.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

/**
 * JWT and refresh-token settings ({@code jwt.*}). Validated at startup: the application
 * refuses to start with a missing or too short signing secret.
 *
 * @param secret              HMAC-SHA signing secret, at least 32 bytes (256 bits)
 * @param expiration          access-token lifetime in milliseconds
 * @param refreshExpiration   refresh-token lifetime in milliseconds
 * @param issuer              value of the {@code iss} claim, checked on every request
 * @param audience            value of the {@code aud} claim, checked on every request
 * @param refreshCookieSecure whether the refresh cookie carries the {@code Secure} flag (keep true outside plain-HTTP dev)
 * @param refreshReuseGrace   milliseconds during which a just-rotated token is still accepted, so that
 *                            two tabs refreshing at the same time are not mistaken for token theft
 */
@Validated
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        @NotBlank String secret,
        @Positive @DefaultValue("900000") long expiration,
        @Positive @DefaultValue("604800000") long refreshExpiration,
        @NotBlank @DefaultValue("scrum-project") String issuer,
        @NotBlank @DefaultValue("scrum-project-web") String audience,
        @DefaultValue("true") boolean refreshCookieSecure,
        @DefaultValue("30000") long refreshReuseGrace) {

    public static final int MIN_SECRET_BYTES = 32;

    /** Defaults and examples that were committed to this repository at some point: anyone can forge tokens with them. */
    private static final Set<String> PUBLISHED_SECRETS = Set.of(
            "change-me-to-a-256-bit-secret-value-in-production",
            "super-secret-key-that-should-be-changed-in-production-256-bits",
            "change-me-to-a-secure-256-bit-key");

    public JwtProperties {
        if (secret != null && secret.startsWith("${")) {
            // ${JWT_SECRET} left unresolved: the environment variable is not set
            throw new IllegalArgumentException(
                    "JWT_SECRET is not set; generate one with: openssl rand -base64 48");
        }
        if (secret != null && secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalArgumentException(
                    "jwt.secret (JWT_SECRET) must be at least " + MIN_SECRET_BYTES + " bytes long");
        }
        if (secret != null && (PUBLISHED_SECRETS.contains(secret) || secret.toLowerCase(Locale.ROOT).contains("change-me"))) {
            throw new IllegalArgumentException(
                    "jwt.secret (JWT_SECRET) is a placeholder published in the repository; generate one with: openssl rand -base64 48");
        }
    }
}
