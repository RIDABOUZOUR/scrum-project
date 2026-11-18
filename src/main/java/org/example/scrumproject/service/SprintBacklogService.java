package org.example.scrumproject.service;

import org.example.scrumproject.dto.sprint.SprintBacklogResponseDto;
import org.example.scrumproject.entity.Sprint;
import org.example.scrumproject.entity.SprintBacklog;

public interface SprintBacklogService {
    SprintBacklog createSprintBacklog(Sprint sprint);

    /** Returns the backlog only if its sprint belongs to the given project, otherwise throws {@code SprintBacklogNotFoundException}. */
    SprintBacklog findEntityInProject(Long projectId, Long sprintId);

    SprintBacklogResponseDto getSprintBacklog(Long projectId, Long sprintId);
    SprintBacklogResponseDto addStoryToBacklog(Long projectId, Long sprintId, Long storyId);
    SprintBacklogResponseDto removeStoryFromBacklog(Long projectId, Long sprintId, Long storyId);
}
