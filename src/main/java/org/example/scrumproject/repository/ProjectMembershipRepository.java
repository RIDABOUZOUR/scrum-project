package org.example.scrumproject.repository;

import org.example.scrumproject.entity.ProjectMembership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMembershipRepository extends JpaRepository<ProjectMembership, Long> {
    List<ProjectMembership> findByProjectId(Long projectId);
    List<ProjectMembership> findByUserId(Long userId);
    Optional<ProjectMembership> findByProjectIdAndUserId(Long projectId, Long userId);
    Optional<ProjectMembership> findByProjectIdAndUserUsername(Long projectId, String username);
    boolean existsByProjectIdAndUserId(Long projectId, Long userId);
}
