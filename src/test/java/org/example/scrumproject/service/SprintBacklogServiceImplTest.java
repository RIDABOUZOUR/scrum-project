package org.example.scrumproject.service;

import org.example.scrumproject.dto.sprint.SprintBacklogResponseDto;
import org.example.scrumproject.entity.Sprint;
import org.example.scrumproject.entity.SprintBacklog;
import org.example.scrumproject.entity.UserStory;
import org.example.scrumproject.enums.Status;
import org.example.scrumproject.mapper.SprintMapper;
import org.example.scrumproject.repository.SprintBacklogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import org.assertj.core.api.Assertions;
import org.example.scrumproject.enums.SprintStatus;
import org.example.scrumproject.exception.BusinessRuleException;
import org.example.scrumproject.exception.UserStoryNotFoundException;

@ExtendWith(MockitoExtension.class)
class SprintBacklogServiceImplTest {

    @Mock
    private SprintBacklogRepository sprintBacklogRepository;
    @Mock
    private SprintMapper sprintMapper;
    @Mock
    private UserStoryService userStoryService;

    private SprintBacklogServiceImpl sprintBacklogService;

    private Sprint sprint;
    private SprintBacklog backlog;
    private UserStory story;

    @BeforeEach
    void setUp() {
        sprintBacklogService = new SprintBacklogServiceImpl(
                sprintBacklogRepository,
                sprintMapper,
                userStoryService
        );

        sprint = new Sprint();
        sprint.setId(1L);

        backlog = SprintBacklog.builder()
                .id(1L)
                .sprint(sprint)
                .build();

        story = new UserStory();
        story.setId(1L);
        story.setStatus(Status.TODO);
    }

    @Test
    void getSprintBacklog_Success() {
        when(sprintBacklogRepository.findBySprintIdAndSprintProjectId(1L, 1L)).thenReturn(Optional.of(backlog));
        when(sprintMapper.toBacklogResponseDto(backlog)).thenReturn(new SprintBacklogResponseDto());

        SprintBacklogResponseDto result = sprintBacklogService.getSprintBacklog(1L, 1L);

        assertThat(result).isNotNull();
        verify(sprintBacklogRepository).findBySprintIdAndSprintProjectId(1L, 1L);
    }

    @Test
    void addStoryToBacklog_Success() {
        when(sprintBacklogRepository.findBySprintIdAndSprintProjectId(1L, 1L)).thenReturn(Optional.of(backlog));
        when(userStoryService.findEntityInProject(1L, 1L)).thenReturn(story);
        when(sprintBacklogRepository.save(backlog)).thenReturn(backlog);
        when(sprintMapper.toBacklogResponseDto(backlog)).thenReturn(new SprintBacklogResponseDto());

        SprintBacklogResponseDto result = sprintBacklogService.addStoryToBacklog(1L, 1L, 1L);

        assertThat(result).isNotNull();
        assertThat(story.getSprintBacklog()).isEqualTo(backlog);
        assertThat(story.getStatus()).isEqualTo(Status.TODO); // planning does not start work
        verify(sprintBacklogRepository).save(backlog);
    }

    @Test
    void addStoryToBacklog_StoryFromOtherProject_Rejected() {
        when(sprintBacklogRepository.findBySprintIdAndSprintProjectId(1L, 1L)).thenReturn(Optional.of(backlog));
        when(userStoryService.findEntityInProject(1L, 99L))
                .thenThrow(new UserStoryNotFoundException("not in project"));

        Assertions.assertThatThrownBy(() -> sprintBacklogService.addStoryToBacklog(1L, 1L, 99L))
                .isInstanceOf(UserStoryNotFoundException.class);
        verify(sprintBacklogRepository, never()).save(any());
    }

    @Test
    void addStoryToBacklog_CompletedSprint_Rejected() {
        sprint.setStatus(SprintStatus.COMPLETED);
        when(sprintBacklogRepository.findBySprintIdAndSprintProjectId(1L, 1L)).thenReturn(Optional.of(backlog));

        Assertions.assertThatThrownBy(() -> sprintBacklogService.addStoryToBacklog(1L, 1L, 1L))
                .isInstanceOf(BusinessRuleException.class);
        verify(sprintBacklogRepository, never()).save(any());
    }
}
