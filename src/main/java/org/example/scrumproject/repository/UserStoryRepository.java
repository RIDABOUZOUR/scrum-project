package org.example.scrumproject.repository;

import org.example.scrumproject.entity.UserStory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserStoryRepository extends JpaRepository<UserStory, Long> {
    Page<UserStory> findAllByProductBacklogProjectId(Long projectId, Pageable pageable);
    List<UserStory> findAllByEpicId(Long epicId);
    Optional<UserStory> findByIdAndProductBacklogProjectId(Long id, Long projectId);
}
