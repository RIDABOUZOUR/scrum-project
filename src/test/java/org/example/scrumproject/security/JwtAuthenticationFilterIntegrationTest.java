package org.example.scrumproject.security;

import org.example.scrumproject.entity.User;
import org.example.scrumproject.enums.SystemRole;
import org.example.scrumproject.repository.UserRepository;
import org.example.scrumproject.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Every way a bearer token can be wrong must end in a clean 401, never a 500 or an authenticated request. */
@IntegrationTest
@Transactional
class JwtAuthenticationFilterIntegrationTest {

    private static final String PROTECTED = "/api/users/me/tasks";

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtService jwtService;
    @Autowired private UserRepository userRepository;
    @Autowired private UserDetailsService userDetailsService;

    @Value("${jwt.secret}") private String secret;

    private UserDetails erin;

    @BeforeEach
    void setUp() {
        userRepository.save(User.builder().username("erin").email("erin@example.com").password("x")
                .systemRoles(new HashSet<>(Set.of(SystemRole.ROLE_USER))).build());
        erin = userDetailsService.loadUserByUsername("erin");
    }

    @Test
    void validToken_isAccepted() throws Exception {
        mockMvc.perform(get(PROTECTED).header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateToken(erin)))
                .andExpect(status().isOk());
    }

    @Test
    void missingToken_is401() throws Exception {
        mockMvc.perform(get(PROTECTED)).andExpect(status().isUnauthorized());
    }

    @Test
    void expiredToken_is401() throws Exception {
        String expired = service(1, "scrum-project").generateToken(erin);
        Thread.sleep(10);

        mockMvc.perform(get(PROTECTED).header(HttpHeaders.AUTHORIZATION, "Bearer " + expired))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("JWT token has expired"));
    }

    @Test
    void malformedToken_is401() throws Exception {
        mockMvc.perform(get(PROTECTED).header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Malformed JWT token"));
    }

    @Test
    void tamperedSignature_is401() throws Exception {
        String token = jwtService.generateToken(erin);
        String tampered = token.substring(0, token.length() - 4) + (token.endsWith("AAAA") ? "BBBB" : "AAAA");

        mockMvc.perform(get(PROTECTED).header(HttpHeaders.AUTHORIZATION, "Bearer " + tampered))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenFromAnotherIssuer_is401() throws Exception {
        String foreign = service(60_000, "another-app").generateToken(erin);

        mockMvc.perform(get(PROTECTED).header(HttpHeaders.AUTHORIZATION, "Bearer " + foreign))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid JWT token"));
    }

    @Test
    void validTokenOfADeletedUser_is401() throws Exception {
        String token = jwtService.generateToken(erin);
        userRepository.delete(userRepository.findByUsername("erin").orElseThrow());
        userRepository.flush();

        mockMvc.perform(get(PROTECTED).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    private JwtService service(long expirationMs, String issuer) {
        return new JwtService(new JwtProperties(secret, expirationMs, 604_800_000L, issuer, "scrum-project-web", true, 0));
    }
}
