package org.example.scrumproject.service;

import org.example.scrumproject.dto.sprint.SprintRequestDto;
import org.example.scrumproject.dto.sprint.SprintResponseDto;
import org.example.scrumproject.entity.*;
import org.example.scrumproject.enums.SprintStatus;
import org.example.scrumproject.enums.Status;
import org.example.scrumproject.exception.SprintNotFoundException;
import org.example.scrumproject.mapper.SprintMapper;
import org.example.scrumproject.mapper.UserStoryMapper;
import org.example.scrumproject.repository.SprintRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SprintServiceImplTest {

    @Mock
    private SprintRepository sprintRepository;
    @Mock
    private SprintBacklogService sprintBacklogService;
    @Mock
    private ProjectService projectService;
    @Mock
    private SprintMapper sprintMapper;
    private SprintServiceImpl sprintService;

    private Project project;
    private Sprint sprint;
    private SprintRequestDto requestDto;
    private SprintResponseDto responseDto;
    private UserStory userStory;

    @BeforeEach
    void setUp() {
        sprintService = new SprintServiceImpl(
                sprintRepository,
                sprintBacklogService,
                projectService,
                sprintMapper
        );

        project = new Project();
        project.setId(1L);

        sprint = Sprint.builder()
                .id(1L)
                .project(project)
                .status(SprintStatus.PLANNED)
                .build();

        requestDto = SprintRequestDto.builder()
                .goal("Test Sprint")
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusWeeks(2))
                .build();

        responseDto = SprintResponseDto.builder()
                .id(1L)
                .status(SprintStatus.PLANNED)
                .build();

        userStory = new UserStory();
        userStory.setId(1L);
        userStory.setStatus(Status.TODO);
    }

    @Test
    void createSprint_Success() {
        when(projectService.findEntityById(1L)).thenReturn(project);
        when(sprintMapper.toEntity(requestDto)).thenReturn(sprint);
        when(sprintRepository.save(any(Sprint.class))).thenReturn(sprint);
        when(sprintBacklogService.createSprintBacklog(any(Sprint.class))).thenReturn(new SprintBacklog());
        when(sprintMapper.toResponseDto(any(Sprint.class))).thenReturn(responseDto);

        SprintResponseDto result = sprintService.createSprint(1L, requestDto);

        assertThat(result).isNotNull();
        verify(sprintRepository).save(any(Sprint.class));
        verify(sprintBacklogService).createSprintBacklog(any(Sprint.class));
    }

    @Test
    void createSprint_InvalidDates_ThrowsException() {
        requestDto.setStartDate(LocalDate.now().plusDays(5));
        requestDto.setEndDate(LocalDate.now().plusDays(2));

        assertThatThrownBy(() -> sprintService.createSprint(1L, requestDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("start date cannot be after end date");
    }

    @Test
    void startSprint_Success() {
        when(sprintRepository.findByIdAndProjectId(1L, 1L)).thenReturn(Optional.of(sprint));
        when(sprintRepository.findByProjectIdAndStatus(1L, SprintStatus.ACTIVE)).thenReturn(Optional.empty());
        when(sprintRepository.save(any(Sprint.class))).thenReturn(sprint);
        when(sprintMapper.toResponseDto(any(Sprint.class))).thenReturn(responseDto);

        SprintResponseDto result = sprintService.startSprint(1L, 1L);

        assertThat(result).isNotNull();
        assertThat(sprint.getStatus()).isEqualTo(SprintStatus.ACTIVE);
        assertThat(sprint.getStartDate()).isEqualTo(LocalDate.now());
    }

    @Test
    void startSprint_AlreadyActive_ThrowsException() {
        when(sprintRepository.findByIdAndProjectId(1L, 1L)).thenReturn(Optional.of(sprint));
        when(sprintRepository.findByProjectIdAndStatus(1L, SprintStatus.ACTIVE)).thenReturn(Optional.of(new Sprint()));

        assertThatThrownBy(() -> sprintService.startSprint(1L, 1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Project already has an active sprint");
    }

    @Test
    void completeSprint_Success() {
        SprintBacklog backlog = new SprintBacklog();
        userStory.setSprintBacklog(backlog);
        backlog.setUserStories(Collections.singletonList(userStory));
        sprint.setSprintBacklog(backlog);

        when(sprintRepository.findByIdAndProjectId(1L, 1L)).thenReturn(Optional.of(sprint));
        when(sprintRepository.save(any(Sprint.class))).thenReturn(sprint);
        when(sprintMapper.toResponseDto(any(Sprint.class))).thenReturn(responseDto);

        sprintService.completeSprint(1L, 1L);

        assertThat(sprint.getStatus()).isEqualTo(SprintStatus.COMPLETED);
        assertThat(sprint.getEndDate()).isEqualTo(LocalDate.now());
        assertThat(userStory.getSprintBacklog()).isNull();
    }


    @Test
    void getSprint_Success() {
        when(sprintRepository.findByIdAndProjectId(1L, 1L)).thenReturn(Optional.of(sprint));
        when(sprintMapper.toResponseDto(sprint)).thenReturn(responseDto);

        SprintResponseDto result = sprintService.getSprint(1L, 1L);

        assertThat(result).isNotNull();
        verify(sprintRepository).findByIdAndProjectId(1L, 1L);
    }

    @Test
    void updateSprint_Success() {
        when(sprintRepository.findByIdAndProjectId(1L, 1L)).thenReturn(Optional.of(sprint));
        when(sprintRepository.save(sprint)).thenReturn(sprint);
        when(sprintMapper.toResponseDto(sprint)).thenReturn(responseDto);

        SprintResponseDto result = sprintService.updateSprint(1L, 1L, requestDto);

        assertThat(result).isNotNull();
        verify(sprintMapper).updateSprintFromDto(requestDto, sprint);
    }

    @Test
    void deleteSprint_Success() {
        SprintBacklog backlog = new SprintBacklog();
        userStory.setSprintBacklog(backlog);
        backlog.setUserStories(new java.util.ArrayList<>(Collections.singletonList(userStory)));
        sprint.setSprintBacklog(backlog);

        when(sprintRepository.findByIdAndProjectId(1L, 1L)).thenReturn(Optional.of(sprint));

        sprintService.deleteSprint(1L, 1L);

        assertThat(userStory.getSprintBacklog()).isNull();
        verify(sprintRepository).delete(sprint);
    }

    @Test
    void findEntityInProject_Success() {
        when(sprintRepository.findByIdAndProjectId(1L, 1L)).thenReturn(Optional.of(sprint));

        Sprint result = sprintService.findEntityInProject(1L, 1L);

        assertThat(result).isEqualTo(sprint);
    }

    @Test
    void findEntityInProject_OtherProject_ThrowsNotFound() {
        when(sprintRepository.findByIdAndProjectId(1L, 2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sprintService.findEntityInProject(2L, 1L))
                .isInstanceOf(SprintNotFoundException.class);
    }

    @Test
    void getSprintsByProject_Success() {
        when(sprintRepository.findAllByProjectId(1L)).thenReturn(Collections.singletonList(sprint));
        when(sprintMapper.toResponseDto(sprint)).thenReturn(responseDto);

        List<SprintResponseDto> results = sprintService.getSprintsByProject(1L);

        assertThat(results).hasSize(1);
    }
}
