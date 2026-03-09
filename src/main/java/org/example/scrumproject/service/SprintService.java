package org.example.scrumproject.service;

import org.example.scrumproject.dto.sprint.SprintRequestDto;
import org.example.scrumproject.dto.sprint.SprintResponseDto;
import org.example.scrumproject.entity.Sprint;

import java.util.List;

public interface SprintService {
    SprintResponseDto createSprint(Long projectId, SprintRequestDto dto);
    SprintResponseDto startSprint(Long sprintId);
    SprintResponseDto completeSprint(Long sprintId);
    SprintResponseDto addStoryToSprint(Long sprintId, Long storyId);
    SprintResponseDto getSprint(Long sprintId);
    List<SprintResponseDto> getSprintsByProject(Long projectId);
    SprintResponseDto updateSprint(Long sprintId, SprintRequestDto dto);
    void deleteSprint(Long sprintId);
    Sprint findEntityById(Long id);
}
