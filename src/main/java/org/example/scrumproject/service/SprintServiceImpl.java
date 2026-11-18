package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.sprint.SprintRequestDto;
import org.example.scrumproject.dto.sprint.SprintResponseDto;
import org.example.scrumproject.entity.*;
import org.example.scrumproject.enums.SprintStatus;
import org.example.scrumproject.enums.Status;
import org.example.scrumproject.exception.BusinessRuleException;
import org.example.scrumproject.exception.SprintNotFoundException;
import org.example.scrumproject.mapper.SprintMapper;
import org.example.scrumproject.repository.SprintRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;


@Service
@RequiredArgsConstructor
@Transactional
public class SprintServiceImpl implements SprintService {

    private final SprintRepository sprintRepository;
    private final SprintBacklogService sprintBacklogService;
    private final ProjectService projectService;
    private final SprintMapper sprintMapper;

    @Override
    public SprintResponseDto createSprint(Long projectId, SprintRequestDto dto) {
        Project project = projectService.findEntityById(projectId);

        Sprint sprint = sprintMapper.toEntity(dto);
        sprint.setProject(project);
        sprint.setStatus(SprintStatus.PLANNED);

        Sprint savedSprint = sprintRepository.save(sprint);

        SprintBacklog backlog = sprintBacklogService.createSprintBacklog(savedSprint);

        savedSprint.setSprintBacklog(backlog);
        return sprintMapper.toResponseDto(savedSprint);
    }

    @Override
    public SprintResponseDto startSprint(Long projectId, Long sprintId) {
        Sprint sprint = findEntityInProject(projectId, sprintId);
        requireTransition(sprint, SprintStatus.ACTIVE);

        sprintRepository.findByProjectIdAndStatus(projectId, SprintStatus.ACTIVE)
                .ifPresent(s -> {
                    throw new BusinessRuleException("Project already has an active sprint: " + s.getId());
                });

        sprint.setStatus(SprintStatus.ACTIVE);
        sprint.setStartDate(LocalDate.now());

        return sprintMapper.toResponseDto(sprintRepository.save(sprint));
    }

    @Override
    public SprintResponseDto completeSprint(Long projectId, Long sprintId) {
        Sprint sprint = findEntityInProject(projectId, sprintId);
        requireTransition(sprint, SprintStatus.COMPLETED);

        SprintBacklog backlog = sprint.getSprintBacklog();
        if (backlog != null && backlog.getUserStories() != null) {
            for (UserStory story : backlog.getUserStories()) {
                if (story.getStatus() != Status.DONE) {
                    story.setSprintBacklog(null);
                }
            }
        }

        sprint.setStatus(SprintStatus.COMPLETED);
        sprint.setEndDate(LocalDate.now());

        return sprintMapper.toResponseDto(sprintRepository.save(sprint));
    }


    @Override
    @Transactional(readOnly = true)
    public SprintResponseDto getSprint(Long projectId, Long sprintId) {
        return sprintMapper.toResponseDto(findEntityInProject(projectId, sprintId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SprintResponseDto> getSprintsByProject(Long projectId) {
        return sprintRepository.findAllByProjectId(projectId).stream()
                .map(sprintMapper::toResponseDto)
                .toList();
    }

    @Override
    public SprintResponseDto updateSprint(Long projectId, Long sprintId, SprintRequestDto dto) {
        Sprint sprint = findEntityInProject(projectId, sprintId);
        if (sprint.getStatus() == SprintStatus.COMPLETED) {
            throw new BusinessRuleException("A completed sprint cannot be modified");
        }
        sprintMapper.updateSprintFromDto(dto, sprint);
        return sprintMapper.toResponseDto(sprintRepository.save(sprint));
    }

    @Override
    public void deleteSprint(Long projectId, Long sprintId) {
        Sprint sprint = findEntityInProject(projectId, sprintId);
        if (sprint.getStatus() == SprintStatus.ACTIVE) {
            throw new BusinessRuleException("An active sprint cannot be deleted; complete it first");
        }
        SprintBacklog backlog = sprint.getSprintBacklog();

        if (backlog != null && backlog.getUserStories() != null) {
            for (UserStory story : backlog.getUserStories()) {
                story.setSprintBacklog(null);
            }
        }

        sprintRepository.delete(sprint);
    }

    @Override
    @Transactional(readOnly = true)
    public Sprint findEntityInProject(Long projectId, Long sprintId) {
        return sprintRepository.findByIdAndProjectId(sprintId, projectId)
                .orElseThrow(() -> new SprintNotFoundException(
                        "Sprint not found with id: " + sprintId + " in project " + projectId));
    }

    private void requireTransition(Sprint sprint, SprintStatus target) {
        SprintStatus current = sprint.getStatus() == null ? SprintStatus.PLANNED : sprint.getStatus();
        if (!current.canTransitionTo(target)) {
            throw new BusinessRuleException("Sprint " + sprint.getId() + " cannot go from " + current + " to " + target);
        }
    }
}
