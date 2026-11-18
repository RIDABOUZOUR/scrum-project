package org.example.scrumproject.repository;

import org.example.scrumproject.entity.Sprint;
import org.example.scrumproject.enums.SprintStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SprintRepository extends JpaRepository<Sprint, Long> {
    List<Sprint> findAllByProjectId(Long projectId);
    Optional<Sprint> findByProjectIdAndStatus(Long projectId, SprintStatus status);
    Optional<Sprint> findByIdAndProjectId(Long id, Long projectId);
}
