package org.example.scrumproject.repository;

import org.example.scrumproject.entity.SprintBacklog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SprintBacklogRepository extends JpaRepository<SprintBacklog, Long> {
    Optional<SprintBacklog> findBySprintId(Long sprintId);
    Optional<SprintBacklog> findBySprintIdAndSprintProjectId(Long sprintId, Long projectId);
}
