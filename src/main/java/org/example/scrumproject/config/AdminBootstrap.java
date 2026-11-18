package org.example.scrumproject.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.scrumproject.entity.User;
import org.example.scrumproject.enums.SystemRole;
import org.example.scrumproject.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

/**
 * Creates the first administrator at startup when ADMIN_USERNAME / ADMIN_PASSWORD / ADMIN_EMAIL are set
 * and the username does not exist yet. Does nothing when the variables are absent.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {

    private static final int MIN_PASSWORD_LENGTH = 12;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:}")
    private String username;

    @Value("${app.admin.password:}")
    private String password;

    @Value("${app.admin.email:}")
    private String email;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (username.isBlank() || password.isBlank() || email.isBlank()) {
            return;
        }
        if (userRepository.existsByUsername(username)) {
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            log.error("ADMIN_PASSWORD must be at least {} characters; admin account '{}' was not created",
                    MIN_PASSWORD_LENGTH, username);
            return;
        }
        userRepository.save(User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(password))
                .systemRoles(new HashSet<>(Set.of(SystemRole.ROLE_ADMIN, SystemRole.ROLE_USER)))
                .build());
        log.info("Bootstrap admin account '{}' created", username);
    }
}
