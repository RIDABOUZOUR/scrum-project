package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.scrumproject.dto.auth.AuthResponse;
import org.example.scrumproject.dto.auth.AuthSession;
import org.example.scrumproject.dto.auth.LoginRequest;
import org.example.scrumproject.dto.auth.RegisterRequest;
import org.example.scrumproject.entity.User;
import org.example.scrumproject.enums.SystemRole;
import org.example.scrumproject.repository.UserRepository;
import org.example.scrumproject.security.JwtService;
import org.example.scrumproject.security.RefreshTokenService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    /** Same message for a taken username and a taken email, so the endpoint does not tell which one exists. */
    static final String ALREADY_IN_USE = "Username or email is already in use";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final RefreshTokenService refreshTokenService;

    @Override
    public AuthSession login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalStateException("User not found after authentication"));

        log.info("User '{}' logged in successfully", user.getUsername());
        return openSession(user);
    }

    @Override
    public AuthSession register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())
                || userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(ALREADY_IN_USE);
        }

        User savedUser = userRepository.save(User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .systemRoles(new HashSet<>(Set.of(SystemRole.ROLE_USER)))
                .build());

        log.info("New user '{}' registered successfully", savedUser.getUsername());
        return openSession(savedUser);
    }

    @Override
    @Transactional(noRollbackFor = BadCredentialsException.class) // keep a reuse-triggered revocation
    public AuthSession refresh(String rawRefreshToken) {
        RefreshTokenService.IssuedToken rotated = refreshTokenService.rotate(rawRefreshToken);
        return new AuthSession(buildResponse(rotated.user()), rotated.rawToken());
    }

    @Override
    public void logout(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);
    }

    private AuthSession openSession(User user) {
        String refreshToken = refreshTokenService.issue(user).rawToken();
        return new AuthSession(buildResponse(user), refreshToken);
    }

    private AuthResponse buildResponse(User user) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String accessToken = jwtService.generateToken(userDetails);
        List<String> roles = user.getSystemRoles().stream().map(Enum::name).toList();
        return AuthResponse.of(accessToken, user.getId(), user.getUsername(), user.getEmail(),
                roles, jwtService.getExpirationSeconds());
    }
}
