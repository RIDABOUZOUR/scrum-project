package org.example.scrumproject.service;

import org.example.scrumproject.dto.auth.AuthResponse;
import org.example.scrumproject.dto.auth.LoginRequest;
import org.example.scrumproject.dto.auth.RegisterRequest;
import org.example.scrumproject.entity.User;
import org.example.scrumproject.enums.SystemRole;
import org.example.scrumproject.repository.UserRepository;
import org.example.scrumproject.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private UserDetailsService userDetailsService;
    @Mock private org.example.scrumproject.security.RefreshTokenService refreshTokenService;

    @InjectMocks
    private AuthServiceImpl authService;

    private User testUser;
    private UserDetails testUserDetails;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("$2a$10$hashedPassword")
                .systemRoles(Set.of(SystemRole.ROLE_USER))
                .build();

        testUserDetails = org.springframework.security.core.userdetails.User.builder()
                .username("testuser")
                .password("$2a$10$hashedPassword")
                .roles("USER")
                .build();
    }

    @Test
    void login_shouldReturnAuthResponseWithToken() {
        LoginRequest request = LoginRequest.builder()
                .username("testuser")
                .password("password123")
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);
        when(userDetailsService.loadUserByUsername("testuser")).thenReturn(testUserDetails);
        when(jwtService.generateToken(testUserDetails)).thenReturn("test-jwt-token");
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(refreshTokenService.issue(testUser))
                .thenReturn(new org.example.scrumproject.security.RefreshTokenService.IssuedToken("raw-refresh", testUser));

        org.example.scrumproject.dto.auth.AuthSession session = authService.login(request);
        AuthResponse response = session.response();
        assertThat(session.refreshToken()).isEqualTo("raw-refresh");

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("test-jwt-token");
        assertThat(response.getUsername()).isEqualTo("testuser");
        assertThat(response.getType()).isEqualTo("Bearer");
        assertThat(response.getUserId()).isEqualTo(1L);
    }

    @Test
    void login_shouldThrowBadCredentials_whenAuthFails() {
        LoginRequest request = LoginRequest.builder()
                .username("testuser")
                .password("wrongpassword")
                .build();

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void register_shouldCreateUserAndReturnToken() {
        RegisterRequest request = RegisterRequest.builder()
                .username("newuser")
                .email("newuser@example.com")
                .password("password123")
                .build();

        User newUser = User.builder()
                .id(2L)
                .username("newuser")
                .email("newuser@example.com")
                .password("$2a$10$encoded")
                .systemRoles(Set.of(SystemRole.ROLE_USER))
                .build();

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("newuser@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenReturn(newUser);
        when(userDetailsService.loadUserByUsername("newuser")).thenReturn(testUserDetails);
        when(jwtService.generateToken(testUserDetails)).thenReturn("new-jwt-token");
        when(refreshTokenService.issue(newUser))
                .thenReturn(new org.example.scrumproject.security.RefreshTokenService.IssuedToken("raw-refresh", newUser));

        AuthResponse response = authService.register(request).response();

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("new-jwt-token");
        assertThat(response.getUsername()).isEqualTo("newuser");
        verify(passwordEncoder).encode("password123");
    }

    @Test
    void register_shouldThrow_whenUsernameAlreadyExists() {
        RegisterRequest request = RegisterRequest.builder()
                .username("testuser")
                .email("other@example.com")
                .password("password123")
                .build();

        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Username or email is already in use");

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_shouldThrow_whenEmailAlreadyExists() {
        RegisterRequest request = RegisterRequest.builder()
                .username("newuser")
                .email("test@example.com")
                .password("password123")
                .build();

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Username or email is already in use");

        verify(userRepository, never()).save(any());
    }
}
