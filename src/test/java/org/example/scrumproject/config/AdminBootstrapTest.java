package org.example.scrumproject.config;

import org.example.scrumproject.entity.User;
import org.example.scrumproject.enums.SystemRole;
import org.example.scrumproject.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminBootstrapTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;

    private AdminBootstrap bootstrap;

    @BeforeEach
    void setUp() {
        bootstrap = new AdminBootstrap(userRepository, passwordEncoder);
    }

    @Test
    void createsTheAdmin_whenConfiguredAndAbsent() {
        configure("root", "a-long-admin-password", "root@example.com");
        when(userRepository.existsByUsername("root")).thenReturn(false);
        when(passwordEncoder.encode("a-long-admin-password")).thenReturn("hashed");

        bootstrap.run(null);

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertThat(saved.getValue().getPassword()).isEqualTo("hashed");
        assertThat(saved.getValue().getSystemRoles()).contains(SystemRole.ROLE_ADMIN, SystemRole.ROLE_USER);
    }

    @Test
    void doesNothing_whenNotConfigured() {
        configure("", "", "");
        bootstrap.run(null);
        verifyNoInteractions(userRepository);
    }

    @Test
    void doesNothing_whenTheAccountAlreadyExists() {
        configure("root", "a-long-admin-password", "root@example.com");
        when(userRepository.existsByUsername("root")).thenReturn(true);

        bootstrap.run(null);

        verify(userRepository, never()).save(any());
    }

    @Test
    void refusesAShortPassword() {
        configure("root", "short", "root@example.com");
        when(userRepository.existsByUsername("root")).thenReturn(false);

        bootstrap.run(null);

        verify(userRepository, never()).save(any());
    }

    private void configure(String username, String password, String email) {
        ReflectionTestUtils.setField(bootstrap, "username", username);
        ReflectionTestUtils.setField(bootstrap, "password", password);
        ReflectionTestUtils.setField(bootstrap, "email", email);
    }
}
