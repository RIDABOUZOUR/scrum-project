package org.example.scrumproject.repository;

import org.example.scrumproject.entity.Epic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface EpicRepository extends JpaRepository<Epic, Long> {
    Page<Epic> findAllByProductBacklogProjectId(Long projectId, Pageable pageable);
    Optional<Epic> findByIdAndProductBacklogProjectId(Long id, Long projectId);
}
