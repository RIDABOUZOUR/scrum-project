package org.example.scrumproject.repository;

import org.example.scrumproject.entity.ProjectMembership;
import org.example.scrumproject.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    @Query("select count(m) from ProjectMembership m where m.project.id = :projectId and :role member of m.roles")
    long countByProjectIdAndRole(@Param("projectId") Long projectId, @Param("role") Role role);
}
