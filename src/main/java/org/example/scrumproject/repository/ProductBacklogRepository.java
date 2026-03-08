package org.example.scrumproject.repository;

import org.example.scrumproject.entity.ProductBacklog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductBacklogRepository extends JpaRepository<ProductBacklog, Long> {
    Optional<ProductBacklog> findByProjectId(Long projectId);
    boolean existsByProjectId(Long projectId);
    void deleteByProjectId(Long projectId);
}
