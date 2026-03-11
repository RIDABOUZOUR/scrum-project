package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.sprint.SprintRequestDto;
import org.example.scrumproject.dto.sprint.SprintResponseDto;
import org.example.scrumproject.entity.*;
import org.example.scrumproject.enums.SprintStatus;
import org.example.scrumproject.enums.Status;
import org.example.scrumproject.exception.SprintNotFoundException;
import org.example.scrumproject.mapper.SprintMapper;
import org.example.scrumproject.repository.SprintRepository;
import org.springframework.context.annotation.Lazy;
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

    @Lazy
    private final SprintService self;

    @Override
    public SprintResponseDto createSprint(Long projectId, SprintRequestDto dto) {
        if (dto.getStartDate() != null && dto.getEndDate() != null && dto.getStartDate().isAfter(dto.getEndDate())) {
            throw new IllegalArgumentException("Sprint start date cannot be after end date");
        }
        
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
    public SprintResponseDto startSprint(Long sprintId) {
        Sprint sprint = self.findEntityById(sprintId);

        Long projectId = sprint.getProject().getId();
        sprintRepository.findByProjectIdAndStatus(projectId, SprintStatus.ACTIVE)
                .ifPresent(s -> {
                    throw new IllegalStateException("Project already has an active sprint: " + s.getId());
                });

        sprint.setStatus(SprintStatus.ACTIVE);
        sprint.setStartDate(LocalDate.now());
        
        return sprintMapper.toResponseDto(sprintRepository.save(sprint));
    }

    @Override
    public SprintResponseDto completeSprint(Long sprintId) {
        Sprint sprint = self.findEntityById(sprintId);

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
    public SprintResponseDto getSprint(Long sprintId) {
        return sprintMapper.toResponseDto(self.findEntityById(sprintId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SprintResponseDto> getSprintsByProject(Long projectId) {
        return sprintRepository.findAllByProjectId(projectId).stream()
                .map(sprintMapper::toResponseDto)
                .toList();
    }

    @Override
    public SprintResponseDto updateSprint(Long sprintId, SprintRequestDto dto) {
        if (dto.getStartDate() != null && dto.getEndDate() != null && dto.getStartDate().isAfter(dto.getEndDate())) {
            throw new IllegalArgumentException("Sprint start date cannot be after end date");
        }
        Sprint sprint = self.findEntityById(sprintId);
        sprintMapper.updateSprintFromDto(dto, sprint);
        return sprintMapper.toResponseDto(sprintRepository.save(sprint));
    }

    @Override
    public void deleteSprint(Long sprintId) {
        Sprint sprint = self.findEntityById(sprintId);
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
    public Sprint findEntityById(Long id) {
        return sprintRepository.findById(id)
                .orElseThrow(() -> new SprintNotFoundException("Sprint not found with id: " + id));
    }
}
