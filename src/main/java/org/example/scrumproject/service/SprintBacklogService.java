package org.example.scrumproject.service;

import org.example.scrumproject.dto.sprint.SprintBacklogResponseDto;
import org.example.scrumproject.entity.Sprint;
import org.example.scrumproject.entity.SprintBacklog;

public interface SprintBacklogService {
    SprintBacklog createSprintBacklog(Sprint sprint);
    SprintBacklog findEntityBySprintId(Long sprintId);
    SprintBacklogResponseDto getSprintBacklog(Long sprintId);
    SprintBacklogResponseDto addStoryToBacklog(Long sprintId, Long storyId);
    SprintBacklogResponseDto removeStoryFromBacklog(Long sprintId, Long storyId);
}
