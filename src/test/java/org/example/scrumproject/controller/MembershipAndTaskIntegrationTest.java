package org.example.scrumproject.controller;

import com.jayway.jsonpath.JsonPath;
import org.example.scrumproject.entity.*;
import org.example.scrumproject.enums.Priority;
import org.example.scrumproject.enums.Role;
import org.example.scrumproject.enums.Status;
import org.example.scrumproject.enums.SystemRole;
import org.example.scrumproject.repository.*;
import org.example.scrumproject.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Member management and tasks, end to end.
 * Fixture: alice = PRODUCT_OWNER, bob = DEVELOPER, carol = not a member; one story in the backlog.
 */
@IntegrationTest
@Transactional
class MembershipAndTaskIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private ProductBacklogRepository productBacklogRepository;
    @Autowired private ProjectMembershipRepository membershipRepository;
    @Autowired private UserStoryRepository userStoryRepository;

    private User alice;
    private User bob;
    private User carol;
    private Project project;
    private UserStory story;

    @BeforeEach
    void setUp() {
        alice = saveUser("alice");
        bob = saveUser("bob");
        carol = saveUser("carol");
        project = projectRepository.save(Project.builder().name("P").description("d")
                .startDate(LocalDate.now()).endDate(LocalDate.now().plusDays(30)).build());
        ProductBacklog backlog = new ProductBacklog();
        backlog.setProject(project);
        backlog = productBacklogRepository.save(backlog);
        addMember(alice, Role.PRODUCT_OWNER);
        addMember(bob, Role.DEVELOPER);
        story = userStoryRepository.save(UserStory.builder().description("As a user I want x So that y")
                .priority(Priority.MUST_HAVE).status(Status.TODO).productBacklog(backlog).build());
    }

    // ── Members ────────────────────────────────────────────────────────────────

    @Test
    void productOwner_managesMembers_andAccessFollows() throws Exception {
        String addCarol = "{\"userId\":" + carol.getId() + ",\"roles\":[\"DEVELOPER\"]}";
        mockMvc.perform(post("/api/projects/{p}/members", project.getId()).with(user("alice"))
                        .contentType(MediaType.APPLICATION_JSON).content(addCarol))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/projects/{p}", project.getId()).with(user("carol")))
                .andExpect(status().isOk());

        // Promote bob: he can now plan sprints
        mockMvc.perform(put("/api/projects/{p}/members/{u}", project.getId(), bob.getId()).with(user("alice"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"roles\":[\"SCRUM_MASTER\"]}"))
                .andExpect(status().isOk());
        String sprint = """
                {"goal":"g","startDate":"%s","endDate":"%s"}
                """.formatted(LocalDate.now().plusDays(1), LocalDate.now().plusDays(14));
        mockMvc.perform(post("/api/projects/{p}/sprints", project.getId()).with(user("bob"))
                        .contentType(MediaType.APPLICATION_JSON).content(sprint))
                .andExpect(status().isCreated());

        // Remove carol: access is gone
        mockMvc.perform(delete("/api/projects/{p}/members/{u}", project.getId(), carol.getId()).with(user("alice")))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/projects/{p}", project.getId()).with(user("carol")))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "bob")
    void developer_cannotManageMembers() throws Exception {
        mockMvc.perform(post("/api/projects/{p}/members", project.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":" + carol.getId() + ",\"roles\":[\"PRODUCT_OWNER\"]}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "alice")
    void addingAnUnknownUser_is404() throws Exception {
        mockMvc.perform(post("/api/projects/{p}/members", project.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":999999,\"roles\":[\"DEVELOPER\"]}"))
                .andExpect(status().isNotFound());
    }

    // ── Tasks ──────────────────────────────────────────────────────────────────

    @Test
    void member_fullTaskLifecycle() throws Exception {
        String tasks = "/api/projects/" + project.getId() + "/productbacklog/userstories/" + story.getId() + "/tasks";

        String created = mockMvc.perform(post(tasks).with(user("bob")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Write the tests\",\"assignedUserId\":" + alice.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.assignedUserId").value(alice.getId()))
                .andReturn().getResponse().getContentAsString();
        long taskId = JsonPath.parse(created).read("$.id", Long.class);

        mockMvc.perform(get(tasks).with(user("bob"))).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/users/me/tasks").with(user("alice")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(taskId));

        mockMvc.perform(put(tasks + "/{t}", taskId).with(user("bob")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Write the tests\",\"status\":\"DONE\",\"assignedUserId\":" + bob.getId() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"))
                .andExpect(jsonPath("$.assignedUserId").value(bob.getId()));

        mockMvc.perform(delete(tasks + "/{t}", taskId).with(user("bob"))).andExpect(status().isNoContent());
        mockMvc.perform(get(tasks + "/{t}", taskId).with(user("bob"))).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "bob")
    void taskCannotBeAssignedToANonMember() throws Exception {
        mockMvc.perform(post("/api/projects/{p}/productbacklog/userstories/{s}/tasks", project.getId(), story.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"x\",\"assignedUserId\":" + carol.getId() + "}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("not a member")));
    }

    @Test
    @WithMockUser(username = "carol")
    void outsider_cannotSeeTasks() throws Exception {
        mockMvc.perform(get("/api/projects/{p}/productbacklog/userstories/{s}/tasks", project.getId(), story.getId()))
                .andExpect(status().isForbidden());
    }

    private User saveUser(String username) {
        return userRepository.save(User.builder().username(username).email(username + "@example.com").password("x")
                .systemRoles(new HashSet<>(Set.of(SystemRole.ROLE_USER))).build());
    }

    private void addMember(User user, Role role) {
        membershipRepository.save(ProjectMembership.builder().project(project).user(user)
                .roles(new HashSet<>(Set.of(role))).build());
    }
}
