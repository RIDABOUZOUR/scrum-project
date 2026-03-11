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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SprintBacklogServiceImplTest {

    @Mock
    private SprintBacklogRepository sprintBacklogRepository;
    @Mock
    private SprintMapper sprintMapper;
    @Mock
    private UserStoryService userStoryService;

    @Mock
    private SprintBacklogService self;

    private SprintBacklogServiceImpl sprintBacklogService;

    private Sprint sprint;
    private SprintBacklog backlog;
    private UserStory story;

    @BeforeEach
    void setUp() {
        sprintBacklogService = new SprintBacklogServiceImpl(
                sprintBacklogRepository,
                sprintMapper,
                userStoryService,
                self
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
        when(self.findEntityBySprintId(1L)).thenReturn(backlog);
        when(sprintMapper.toBacklogResponseDto(backlog)).thenReturn(new SprintBacklogResponseDto());

        SprintBacklogResponseDto result = sprintBacklogService.getSprintBacklog(1L);

        assertThat(result).isNotNull();
        verify(self).findEntityBySprintId(1L);
    }

    @Test
    void addStoryToBacklog_Success() {
        when(self.findEntityBySprintId(1L)).thenReturn(backlog);
        when(userStoryService.findEntityById(1L)).thenReturn(story);
        when(sprintBacklogRepository.save(backlog)).thenReturn(backlog);
        when(sprintMapper.toBacklogResponseDto(backlog)).thenReturn(new SprintBacklogResponseDto());

        SprintBacklogResponseDto result = sprintBacklogService.addStoryToBacklog(1L, 1L);

        assertThat(result).isNotNull();
        assertThat(story.getSprintBacklog()).isEqualTo(backlog);
        assertThat(story.getStatus()).isEqualTo(Status.IN_PROGRESS);
        verify(sprintBacklogRepository).save(backlog);
    }
}
