package org.example.scrumproject.service;

import org.example.scrumproject.dto.sprint.SprintRequestDto;
import org.example.scrumproject.dto.sprint.SprintResponseDto;
import org.example.scrumproject.entity.Sprint;

import java.util.List;

public interface SprintService {
    SprintResponseDto createSprint(Long projectId, SprintRequestDto dto);
    SprintResponseDto startSprint(Long projectId, Long sprintId);
    SprintResponseDto completeSprint(Long projectId, Long sprintId);
    SprintResponseDto getSprint(Long projectId, Long sprintId);
    List<SprintResponseDto> getSprintsByProject(Long projectId);
    SprintResponseDto updateSprint(Long projectId, Long sprintId, SprintRequestDto dto);
    void deleteSprint(Long projectId, Long sprintId);

    /** Returns the sprint only if it belongs to the given project, otherwise throws {@code SprintNotFoundException}. */
    Sprint findEntityInProject(Long projectId, Long sprintId);
}
