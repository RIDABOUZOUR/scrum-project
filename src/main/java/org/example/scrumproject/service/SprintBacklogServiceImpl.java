package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.sprint.SprintBacklogResponseDto;
import org.example.scrumproject.entity.Sprint;
import org.example.scrumproject.entity.SprintBacklog;
import org.example.scrumproject.entity.UserStory;
import org.example.scrumproject.enums.Status;
import org.example.scrumproject.exception.SprintBacklogNotFoundException;
import org.example.scrumproject.mapper.SprintMapper;
import org.example.scrumproject.repository.SprintBacklogRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SprintBacklogServiceImpl implements SprintBacklogService {

    private final SprintBacklogRepository sprintBacklogRepository;
    private final SprintMapper sprintMapper;
    private final UserStoryService userStoryService;

    @Lazy
    private final SprintBacklogService self;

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
                .orElseThrow(() -> new SprintBacklogNotFoundException("Sprint backlog not found for sprint id: " + sprintId));
    }

    @Override
    @Transactional(readOnly = true)
    public SprintBacklogResponseDto getSprintBacklog(Long sprintId) {
        return sprintMapper.toBacklogResponseDto(self.findEntityBySprintId(sprintId));
    }

    @Override
    public SprintBacklogResponseDto addStoryToBacklog(Long sprintId, Long storyId) {
        SprintBacklog backlog = self.findEntityBySprintId(sprintId);
        UserStory story = userStoryService.findEntityById(storyId);

        // Dissociate from old backlog if any
        if (story.getSprintBacklog() != null) {
            story.getSprintBacklog().getUserStories().remove(story);
        }

        // Set bidirectional relationship
        story.setSprintBacklog(backlog);
        if (backlog.getUserStories() == null) {
            backlog.setUserStories(new java.util.ArrayList<>());
        }
        if (!backlog.getUserStories().contains(story)) {
            backlog.getUserStories().add(story);
        }

        story.setStatus(Status.IN_PROGRESS);
        
        // Save the story (indirectly via service or directly via repository)
        // UserStoryService already has an update logic
        
        return sprintMapper.toBacklogResponseDto(sprintBacklogRepository.save(backlog));
    }

    @Override
    public SprintBacklogResponseDto removeStoryFromBacklog(Long sprintId, Long storyId) {
        SprintBacklog backlog = self.findEntityBySprintId(sprintId);
        UserStory story = userStoryService.findEntityById(storyId);

        if (backlog.getUserStories() != null) {
            backlog.getUserStories().remove(story);
        }
        if (story.getSprintBacklog() != null && story.getSprintBacklog().getId().equals(backlog.getId())) {
            story.setSprintBacklog(null);
            story.setStatus(Status.TODO);
        }

        return sprintMapper.toBacklogResponseDto(sprintBacklogRepository.save(backlog));
    }
}
