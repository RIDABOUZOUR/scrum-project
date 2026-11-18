package org.example.scrumproject.repository;

import org.example.scrumproject.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectRepository extends JpaRepository<Project,Long> {
    Page<Project> findDistinctByMembershipsUserUsername(String username, Pageable pageable);
}
