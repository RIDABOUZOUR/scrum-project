package org.example.scrumproject.controller;

import jakarta.servlet.http.Cookie;
import org.example.scrumproject.entity.User;
import org.example.scrumproject.enums.SystemRole;
import org.example.scrumproject.repository.RefreshTokenRepository;
import org.example.scrumproject.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Refresh-token lifecycle. Deliberately NOT @Transactional: each request runs in its own
 * transaction, as in production, so revocations are really committed between calls.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RefreshTokenFlowIntegrationTest {

    private static final String COOKIE = "refresh_token";

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private RefreshTokenRepository refreshTokenRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.save(User.builder()
                .username("dora").email("dora@example.com")
                .password(passwordEncoder.encode("dora-password"))
                .systemRoles(new HashSet<>(Set.of(SystemRole.ROLE_USER)))
                .build());
    }

    @AfterEach
    void cleanUp() {
        refreshTokenRepository.deleteAll();
        userRepository.findByUsername("dora").ifPresent(userRepository::delete);
    }

    @Test
    void login_setsHardenedRefreshCookie_andKeepsTokenOutOfBody() throws Exception {
        MockHttpServletResponse response = login("dora-password");

        String setCookie = response.getHeader(HttpHeaders.SET_COOKIE);
        assertThat(setCookie)
                .startsWith(COOKIE + "=")
                .contains("HttpOnly", "Secure", "SameSite=Strict", "Path=/api/auth", "Max-Age=");
        assertThat(response.getContentAsString()).doesNotContain(cookieValue(response));
        assertThat(response.getContentAsString()).contains("\"expiresIn\":3600");
    }

    @Test
    void refresh_rotatesToken_andOldTokenCannotBeReused() throws Exception {
        String first = cookieValue(login("dora-password"));

        MockHttpServletResponse refreshed = mockMvc.perform(post("/api/auth/refresh").cookie(new Cookie(COOKIE, first)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn().getResponse();
        String second = cookieValue(refreshed);
        assertThat(second).isNotBlank().isNotEqualTo(first);

        // The new access token works
        String accessToken = com.jayway.jsonpath.JsonPath.read(refreshed.getContentAsString(), "$.token");
        mockMvc.perform(get("/api/users/me/tasks").header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
                .andExpect(status().isOk());

        // Replaying the first token is treated as theft: 401, cookie cleared...
        mockMvc.perform(post("/api/auth/refresh").cookie(new Cookie(COOKIE, first)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Your session has expired, please log in again"))
                .andExpect(result -> assertThat(result.getResponse().getHeader(HttpHeaders.SET_COOKIE)).contains("Max-Age=0"));

        // ...and every session of the user is revoked, including the legitimate second token
        mockMvc.perform(post("/api/auth/refresh").cookie(new Cookie(COOKIE, second)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logout_revokesRefreshToken() throws Exception {
        String token = cookieValue(login("dora-password"));

        mockMvc.perform(post("/api/auth/logout").cookie(new Cookie(COOKIE, token)))
                .andExpect(status().isNoContent())
                .andExpect(result -> assertThat(result.getResponse().getHeader(HttpHeaders.SET_COOKIE)).contains("Max-Age=0"));

        mockMvc.perform(post("/api/auth/refresh").cookie(new Cookie(COOKIE, token)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refresh_withoutCookie_is401() throws Exception {
        mockMvc.perform(post("/api/auth/refresh")).andExpect(status().isUnauthorized());
    }

    @Test
    void passwordChange_revokesOtherSessions_butKeepsCurrentOne() throws Exception {
        String otherDevice = cookieValue(login("dora-password"));
        MockHttpServletResponse current = login("dora-password");
        String accessToken = com.jayway.jsonpath.JsonPath.read(current.getContentAsString(), "$.token");

        MockHttpServletResponse changed = mockMvc.perform(put("/api/users/me/password")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"dora-password\",\"newPassword\":\"brand-new-password\"}"))
                .andExpect(status().isNoContent())
                .andReturn().getResponse();

        mockMvc.perform(post("/api/auth/refresh").cookie(new Cookie(COOKIE, otherDevice)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/refresh").cookie(new Cookie(COOKIE, cookieValue(changed))))
                .andExpect(status().isOk());
    }

    private MockHttpServletResponse login(String password) throws Exception {
        return mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"dora\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse();
    }

    private static String cookieValue(MockHttpServletResponse response) {
        String header = response.getHeader(HttpHeaders.SET_COOKIE);
        assertThat(header).as("Set-Cookie header").isNotNull().startsWith(COOKIE + "=");
        return header.substring((COOKIE + "=").length(), header.indexOf(';'));
    }
}
