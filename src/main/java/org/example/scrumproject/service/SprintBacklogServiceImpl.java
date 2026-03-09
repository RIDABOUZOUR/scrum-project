package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.entity.Sprint;
import org.example.scrumproject.entity.SprintBacklog;
import org.example.scrumproject.repository.SprintBacklogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SprintBacklogServiceImpl implements SprintBacklogService {

    private final SprintBacklogRepository sprintBacklogRepository;

    @Override
    public SprintBacklog createSprintBacklog(Sprint sprint) {
        SprintBacklog backlog = SprintBacklog.builder()
                .sprint(sprint)
                .build();
        return sprintBacklogRepository.save(backlog);
    }

    @Override
    @Transactional(readOnly = true)
    public SprintBacklog findEntityBySprintId(Long sprintId) {
        return sprintBacklogRepository.findBySprintId(sprintId)
                .orElse(null); // Or throw exception if preferred, but usually sprint has one
    }
}
