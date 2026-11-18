package org.example.scrumproject.repository;

import org.example.scrumproject.entity.Project;
import org.example.scrumproject.entity.Sprint;
import org.example.scrumproject.entity.User;
import org.example.scrumproject.enums.SprintStatus;
import org.example.scrumproject.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Rules enforced by PostgreSQL itself (Flyway migrations), even if the service checks are bypassed,
 * e.g. by two concurrent requests.
 */
@IntegrationTest
@Transactional
class DatabaseConstraintsIntegrationTest {

    @Autowired private ProjectRepository projectRepository;
    @Autowired private SprintRepository sprintRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void secondActiveSprintInTheSameProject_isRejected() {
        Project project = projectRepository.save(Project.builder().name("p").startDate(LocalDate.now()).build());
        sprintRepository.saveAndFlush(sprint(project, SprintStatus.ACTIVE));

        assertThatThrownBy(() -> sprintRepository.saveAndFlush(sprint(project, SprintStatus.ACTIVE)))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uk_sprint_one_active_per_project");
    }

    @Test
    void activeSprintsInDifferentProjects_andPlannedSprints_areAllowed() {
        Project a = projectRepository.save(Project.builder().name("a").build());
        Project b = projectRepository.save(Project.builder().name("b").build());

        assertThatCode(() -> {
            sprintRepository.saveAndFlush(sprint(a, SprintStatus.ACTIVE));
            sprintRepository.saveAndFlush(sprint(b, SprintStatus.ACTIVE));
            sprintRepository.saveAndFlush(sprint(a, SprintStatus.PLANNED));
            sprintRepository.saveAndFlush(sprint(a, SprintStatus.PLANNED));
        }).doesNotThrowAnyException();
    }

    @Test
    void duplicateUsername_isRejected() {
        userRepository.saveAndFlush(user("same", "one@example.com"));

        assertThatThrownBy(() -> userRepository.saveAndFlush(user("same", "two@example.com")))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uk_users_username");
    }

    private static Sprint sprint(Project project, SprintStatus status) {
        return Sprint.builder().goal("g").status(status).project(project).build();
    }

    private static User user(String username, String email) {
        return User.builder().username(username).email(email).password("x").build();
    }
}
