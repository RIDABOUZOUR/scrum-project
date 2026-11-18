package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.sprint.SprintBacklogResponseDto;
import org.example.scrumproject.entity.Sprint;
import org.example.scrumproject.entity.SprintBacklog;
import org.example.scrumproject.entity.UserStory;
import org.example.scrumproject.enums.SprintStatus;
import org.example.scrumproject.enums.Status;
import org.example.scrumproject.exception.BusinessRuleException;
import org.example.scrumproject.exception.SprintBacklogNotFoundException;
import org.example.scrumproject.mapper.SprintMapper;
import org.example.scrumproject.repository.SprintBacklogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Transactional
public class SprintBacklogServiceImpl implements SprintBacklogService {

    private final SprintBacklogRepository sprintBacklogRepository;
    private final SprintMapper sprintMapper;
    private final UserStoryService userStoryService;

    @Override
    public SprintBacklog createSprintBacklog(Sprint sprint) {
        SprintBacklog backlog = SprintBacklog.builder()
                .sprint(sprint)
                .build();
        return sprintBacklogRepository.save(backlog);
    }

    @Override
    @Transactional(readOnly = true)
    public SprintBacklog findEntityInProject(Long projectId, Long sprintId) {
        return sprintBacklogRepository.findBySprintIdAndSprintProjectId(sprintId, projectId)
                .orElseThrow(() -> new SprintBacklogNotFoundException(
                        "Sprint backlog not found for sprint id: " + sprintId + " in project " + projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public SprintBacklogResponseDto getSprintBacklog(Long projectId, Long sprintId) {
        return sprintMapper.toBacklogResponseDto(findEntityInProject(projectId, sprintId));
    }

    @Override
    public SprintBacklogResponseDto addStoryToBacklog(Long projectId, Long sprintId, Long storyId) {
        SprintBacklog backlog = findEntityInProject(projectId, sprintId);
        requireNotCompleted(backlog);
        // The story must belong to the same project as the sprint
        UserStory story = userStoryService.findEntityInProject(projectId, storyId);

        // Dissociate from old backlog if any
        if (story.getSprintBacklog() != null) {
            story.getSprintBacklog().getUserStories().remove(story);
        }

        // Set bidirectional relationship
        story.setSprintBacklog(backlog);
        if (backlog.getUserStories() == null) {
            backlog.setUserStories(new ArrayList<>());
        }
        if (!backlog.getUserStories().contains(story)) {
            backlog.getUserStories().add(story);
        }

        // Planning a story does not mean work has started: its status is left unchanged.

        return sprintMapper.toBacklogResponseDto(sprintBacklogRepository.save(backlog));
    }

    @Override
    public SprintBacklogResponseDto removeStoryFromBacklog(Long projectId, Long sprintId, Long storyId) {
        SprintBacklog backlog = findEntityInProject(projectId, sprintId);
        requireNotCompleted(backlog);
        UserStory story = userStoryService.findEntityInProject(projectId, storyId);

        if (backlog.getUserStories() != null) {
            backlog.getUserStories().remove(story);
        }
        if (story.getSprintBacklog() != null && story.getSprintBacklog().getId().equals(backlog.getId())) {
            story.setSprintBacklog(null);
            story.setStatus(Status.TODO);
        }

        return sprintMapper.toBacklogResponseDto(sprintBacklogRepository.save(backlog));
    }

    private void requireNotCompleted(SprintBacklog backlog) {
        if (backlog.getSprint() != null && backlog.getSprint().getStatus() == SprintStatus.COMPLETED) {
            throw new BusinessRuleException("The backlog of a completed sprint cannot be changed");
        }
    }
}
