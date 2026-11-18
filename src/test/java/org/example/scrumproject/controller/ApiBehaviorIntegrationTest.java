package org.example.scrumproject.controller;

import org.example.scrumproject.entity.*;
import org.example.scrumproject.enums.Priority;
import org.example.scrumproject.enums.Role;
import org.example.scrumproject.enums.SprintStatus;
import org.example.scrumproject.enums.Status;
import org.example.scrumproject.enums.SystemRole;
import org.example.scrumproject.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.hamcrest.Matchers;

/**
 * Phase 2 behaviour: error codes, sprint lifecycle, partial story update, password change, validation groups.
 * Fixture: alice = PRODUCT_OWNER and bob = DEVELOPER of one project, with an epic and a story linked to it.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiBehaviorIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private UserRepository userRepository;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private ProductBacklogRepository productBacklogRepository;
    @Autowired private ProjectMembershipRepository membershipRepository;
    @Autowired private SprintRepository sprintRepository;
    @Autowired private EpicRepository epicRepository;
    @Autowired private UserStoryRepository userStoryRepository;

    private User bob;
    private Project project;
    private Epic epic;
    private UserStory story;

    @BeforeEach
    void setUp() {
        User alice = saveUser("alice", "alice-password");
        bob = saveUser("bob", "bob-password");

        project = projectRepository.save(Project.builder()
                .name("Project").description("desc")
                .startDate(LocalDate.now().minusDays(30))   // already started
                .endDate(LocalDate.now().plusDays(30))
                .build());
        ProductBacklog backlog = new ProductBacklog();
        backlog.setProject(project);
        backlog = productBacklogRepository.save(backlog);

        addMember(alice, Role.PRODUCT_OWNER);
        addMember(bob, Role.DEVELOPER);

        epic = epicRepository.save(Epic.builder().title("Epic").productBacklog(backlog).build());
        story = userStoryRepository.save(UserStory.builder()
                .description("As a user I want x So that y")
                .priority(Priority.MUST_HAVE)
                .status(Status.TODO)
                .productBacklog(backlog)
                .epic(epic)
                .build());
    }

    // ── Story status PATCH keeps the other fields (bug B6) ─────────────────────

    @Test
    @WithMockUser(username = "bob")
    void patchStatus_changesOnlyStatus_andKeepsEpic() throws Exception {
        mockMvc.perform(patch("/api/projects/{p}/productbacklog/userstories/{id}/status", project.getId(), story.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DONE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"))
                .andExpect(jsonPath("$.epicId").value(epic.getId()));
    }

    @Test
    @WithMockUser(username = "bob")
    void patchStatus_withoutStatus_is400() throws Exception {
        mockMvc.perform(patch("/api/projects/{p}/productbacklog/userstories/{id}/status", project.getId(), story.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.status").exists());
    }

    // ── Sprint lifecycle (409 instead of 500 / silent bypass) ──────────────────

    @Test
    @WithMockUser(username = "alice")
    void startingAnAlreadyActiveSprint_is409() throws Exception {
        Sprint sprint = saveSprint(SprintStatus.PLANNED);

        mockMvc.perform(post("/api/projects/{p}/sprints/{s}/start", project.getId(), sprint.getId()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/projects/{p}/sprints/{s}/start", project.getId(), sprint.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @WithMockUser(username = "alice")
    void secondActiveSprintInProject_is409() throws Exception {
        saveSprint(SprintStatus.ACTIVE);
        Sprint planned = saveSprint(SprintStatus.PLANNED);

        mockMvc.perform(post("/api/projects/{p}/sprints/{s}/start", project.getId(), planned.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(Matchers.containsString("already has an active sprint")));
    }

    @Test
    @WithMockUser(username = "alice")
    void putCannotChangeSprintStatus() throws Exception {
        Sprint sprint = saveSprint(SprintStatus.PLANNED);
        String body = """
                {"goal":"g","startDate":"%s","endDate":"%s","status":"ACTIVE"}
                """.formatted(LocalDate.now().plusDays(1), LocalDate.now().plusDays(10));

        mockMvc.perform(put("/api/projects/{p}/sprints/{s}", project.getId(), sprint.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PLANNED"));
    }

    // ── Validation groups and @ValidDateRange ──────────────────────────────────

    @Test
    @WithMockUser(username = "alice")
    void updatingAStartedProject_isAllowed() throws Exception {
        String body = """
                {"name":"Renamed","description":"desc","startDate":"%s","endDate":"%s"}
                """.formatted(project.getStartDate(), project.getEndDate());

        mockMvc.perform(put("/api/projects/{id}", project.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Renamed"));
    }

    @Test
    @WithMockUser(username = "alice")
    void creatingProjectWithEndBeforeStart_is400WithMessage() throws Exception {
        String body = """
                {"name":"P","description":"d","startDate":"%s","endDate":"%s"}
                """.formatted(LocalDate.now().plusDays(10), LocalDate.now().plusDays(2));

        mockMvc.perform(post("/api/projects").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(Matchers.containsString("Start date cannot be after end date")));
    }

    @Test
    @WithMockUser(username = "root", roles = "ADMIN")
    void creatingUserWithoutPassword_is400() throws Exception {
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"newbie\",\"email\":\"newbie@example.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    // ── Password change ────────────────────────────────────────────────────────

    @Test
    @WithMockUser(username = "bob")
    void userCannotSetPasswordThroughProfileUpdate() throws Exception {
        mockMvc.perform(put("/api/users/{id}", bob.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"bob\",\"email\":\"bob@example.com\",\"password\":\"new-password\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "bob")
    void changePassword_requiresCorrectCurrentPassword() throws Exception {
        mockMvc.perform(put("/api/users/me/password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"wrong-password\",\"newPassword\":\"new-password\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Current password is incorrect"));

        mockMvc.perform(put("/api/users/me/password").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"bob-password\",\"newPassword\":\"new-password\"}"))
                .andExpect(status().isNoContent());

        assertThat(passwordEncoder.matches("new-password", userRepository.findByUsername("bob").orElseThrow().getPassword()))
                .isTrue();
    }

    // ── Error mapping (was 500) ────────────────────────────────────────────────

    @Test
    @WithMockUser(username = "alice")
    void malformedJson_is400() throws Exception {
        mockMvc.perform(post("/api/projects").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @WithMockUser(username = "alice")
    void nonNumericId_is400() throws Exception {
        mockMvc.perform(get("/api/projects/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "alice")
    void removingUnknownMember_is404() throws Exception {
        mockMvc.perform(delete("/api/projects/{p}/members/{u}", project.getId(), 999_999L))
                .andExpect(status().isNotFound());
    }

    // ── Fixture helpers ────────────────────────────────────────────────────────

    private Sprint saveSprint(SprintStatus status) {
        return sprintRepository.save(Sprint.builder().goal("Sprint").status(status).project(project).build());
    }

    private User saveUser(String username, String rawPassword) {
        return userRepository.save(User.builder()
                .username(username)
                .email(username + "@example.com")
                .password(passwordEncoder.encode(rawPassword))
                .systemRoles(new HashSet<>(Set.of(SystemRole.ROLE_USER)))
                .build());
    }

    private void addMember(User user, Role role) {
        membershipRepository.save(ProjectMembership.builder()
                .project(project).user(user).roles(new HashSet<>(Set.of(role))).build());
    }
}
