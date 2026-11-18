package org.example.scrumproject.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.scrumproject.dto.sprint.SprintRequestDto;
import org.example.scrumproject.dto.user.UserRequestDto;
import org.example.scrumproject.entity.*;
import org.example.scrumproject.enums.Role;
import org.example.scrumproject.enums.SprintStatus;
import org.example.scrumproject.enums.SystemRole;
import org.example.scrumproject.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end checks of the authorization rules.
 * Fixture: alice = PRODUCT_OWNER of project A, bob = DEVELOPER of project A,
 * carol = PRODUCT_OWNER of project B (outsider to A).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthorizationIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private ProductBacklogRepository productBacklogRepository;
    @Autowired private ProjectMembershipRepository membershipRepository;
    @Autowired private SprintRepository sprintRepository;

    private User alice;
    private User bob;
    private User carol;
    private Project projectA;
    private Project projectB;
    private Sprint sprintA;

    @BeforeEach
    void setUp() {
        alice = saveUser("alice");
        bob = saveUser("bob");
        carol = saveUser("carol");

        projectA = saveProject("Project A");
        projectB = saveProject("Project B");

        addMember(projectA, alice, Role.PRODUCT_OWNER);
        addMember(projectA, bob, Role.DEVELOPER);
        addMember(projectB, carol, Role.PRODUCT_OWNER);

        sprintA = sprintRepository.save(Sprint.builder()
                .goal("Sprint A1")
                .status(SprintStatus.PLANNED)
                .project(projectA)
                .build());
    }

    // ── Users ──────────────────────────────────────────────────────────────────

    @Test
    @WithMockUser(username = "bob")
    void nonAdmin_cannotDeleteAnotherUser() throws Exception {
        mockMvc.perform(delete("/api/users/{id}", alice.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "bob")
    void nonAdmin_cannotChangeAnotherUsersAccount() throws Exception {
        UserRequestDto takeover = UserRequestDto.builder()
                .username("alice").email("alice@example.com").password("hijacked-password").build();

        mockMvc.perform(put("/api/users/{id}", alice.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(takeover)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "bob")
    void user_canUpdateOwnAccount() throws Exception {
        UserRequestDto self = UserRequestDto.builder()
                .username("bob").email("bob-new@example.com").build();

        mockMvc.perform(put("/api/users/{id}", bob.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(self)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "bob")
    void nonAdmin_cannotListUsersWithEmails_butCanUseDirectory() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/users/directory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").exists())
                .andExpect(jsonPath("$[0].email").doesNotExist());
    }

    @Test
    @WithMockUser(username = "root", roles = "ADMIN")
    void admin_canListAndDeleteUsers() throws Exception {
        mockMvc.perform(get("/api/users")).andExpect(status().isOk());
        mockMvc.perform(delete("/api/users/{id}", carol.getId())).andExpect(status().isNoContent());
    }

    // ── Projects ───────────────────────────────────────────────────────────────

    @Test
    @WithMockUser(username = "carol")
    void outsider_cannotReadUpdateOrDeleteProject() throws Exception {
        mockMvc.perform(get("/api/projects/{id}", projectA.getId()))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/projects/{id}", projectA.getId()))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/projects/{id}/sprints", projectA.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "bob")
    void developer_canReadProject_butCannotDeleteIt() throws Exception {
        mockMvc.perform(get("/api/projects/{id}", projectA.getId()))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/projects/{id}", projectA.getId()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "carol")
    void projectList_containsOnlyMemberProjects() throws Exception {
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Project B"));
    }

    @Test
    @WithMockUser(username = "bob")
    void creator_becomesProductOwnerOfNewProject() throws Exception {
        String body = """
                {"name":"Bob's project","description":"desc","startDate":"%s","endDate":"%s"}
                """.formatted(LocalDate.now(), LocalDate.now().plusDays(30));

        String response = mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long newId = objectMapper.readTree(response).get("id").asLong();

        // As PRODUCT_OWNER, bob can now manage it
        mockMvc.perform(get("/api/projects/{id}", newId)).andExpect(status().isOk());
        mockMvc.perform(delete("/api/projects/{id}", newId)).andExpect(status().isNoContent());
    }

    // ── Sprints (role inside the project + cross-project isolation) ────────────

    @Test
    @WithMockUser(username = "bob")
    void developer_cannotCreateSprint() throws Exception {
        mockMvc.perform(post("/api/projects/{id}/sprints", projectA.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validSprint())))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "alice")
    void productOwner_canCreateSprint() throws Exception {
        mockMvc.perform(post("/api/projects/{id}/sprints", projectA.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validSprint())))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(username = "carol")
    void sprintOfAnotherProject_isNotReachableThroughOwnProjectPath() throws Exception {
        // carol is PO of project B and tries to act on project A's sprint via /projects/B/...
        mockMvc.perform(get("/api/projects/{p}/sprints/{s}", projectB.getId(), sprintA.getId()))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/projects/{p}/sprints/{s}", projectB.getId(), sprintA.getId()))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/projects/{p}/sprints/{s}/start", projectB.getId(), sprintA.getId()))
                .andExpect(status().isNotFound());
    }

    // ── Fixture helpers ────────────────────────────────────────────────────────

    private SprintRequestDto validSprint() {
        return SprintRequestDto.builder()
                .goal("New sprint")
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(15))
                .build();
    }

    private User saveUser(String username) {
        return userRepository.save(User.builder()
                .username(username)
                .email(username + "@example.com")
                .password("{noop}irrelevant")
                .systemRoles(new HashSet<>(Set.of(SystemRole.ROLE_USER)))
                .build());
    }

    private Project saveProject(String name) {
        Project project = projectRepository.save(Project.builder()
                .name(name)
                .description("desc")
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusMonths(1))
                .build());
        ProductBacklog backlog = new ProductBacklog();
        backlog.setProject(project);
        productBacklogRepository.save(backlog);
        return project;
    }

    private void addMember(Project project, User user, Role role) {
        membershipRepository.save(ProjectMembership.builder()
                .project(project)
                .user(user)
                .roles(new HashSet<>(Set.of(role)))
                .build());
    }
}
