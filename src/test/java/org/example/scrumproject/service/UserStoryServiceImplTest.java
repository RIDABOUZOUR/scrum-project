package org.example.scrumproject.service;

import org.example.scrumproject.dto.userstory.UserStoryRequestDto;
import org.example.scrumproject.dto.userstory.UserStoryResponseDto;
import org.example.scrumproject.entity.Epic;
import org.example.scrumproject.entity.ProductBacklog;
import org.example.scrumproject.entity.UserStory;
import org.example.scrumproject.enums.Priority;
import org.example.scrumproject.enums.Status;
import org.example.scrumproject.mapper.UserStoryMapper;
import org.example.scrumproject.repository.EpicRepository;
import org.example.scrumproject.repository.ProductBacklogRepository;
import org.example.scrumproject.repository.UserStoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserStoryServiceImplTest {

    @Mock
    private UserStoryRepository userStoryRepository;
    @Mock
    private ProductBacklogRepository productBacklogRepository;
    @Mock
    private EpicRepository epicRepository;
    @Mock
    private UserStoryMapper userStoryMapper;

    @InjectMocks
    private UserStoryServiceImpl userStoryService;

    private Long projectId = 1L;
    private Long usId = 1L;
    private ProductBacklog backlog;
    private UserStory userStory;
    private UserStoryRequestDto requestDto;
    private UserStoryResponseDto responseDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        backlog = new ProductBacklog();
        backlog.setId(1L);

        userStory = UserStory.builder()
                .id(usId)
                .description("As a user I want to test So that it works")
                .priority(Priority.MUST_HAVE)
                .status(Status.TODO)
                .productBacklog(backlog)
                .build();

        requestDto = UserStoryRequestDto.builder()
                .description("As a user I want to test So that it works")
                .priority(Priority.MUST_HAVE)
                .build();

        responseDto = UserStoryResponseDto.builder()
                .id(usId)
                .description("As a user I want to test So that it works")
                .productBacklogId(1L)
                .build();
    }

    @Test
    void testCreateUserStory() {
        when(productBacklogRepository.findByProjectId(projectId)).thenReturn(Optional.of(backlog));
        when(userStoryMapper.toEntity(requestDto)).thenReturn(userStory);
        when(userStoryRepository.save(any(UserStory.class))).thenReturn(userStory);
        when(userStoryMapper.toResponseDto(userStory)).thenReturn(responseDto);

        UserStoryResponseDto result = userStoryService.createUserStory(projectId, requestDto);

        assertThat(result).isNotNull();
        verify(userStoryRepository).save(any(UserStory.class));
    }

    @Test
    void testUpdateUserStory_WithEpic() {
        Long epicId = 10L;
        Epic epic = Epic.builder().id(epicId).build();
        requestDto.setEpicId(epicId);

        when(userStoryRepository.findById(usId)).thenReturn(Optional.of(userStory));
        when(epicRepository.findById(epicId)).thenReturn(Optional.of(epic));
        when(userStoryRepository.save(any(UserStory.class))).thenReturn(userStory);
        when(userStoryMapper.toResponseDto(userStory)).thenReturn(responseDto);

        UserStoryResponseDto result = userStoryService.updateUserStory(usId, requestDto);

        assertThat(result).isNotNull();
        verify(epicRepository).findById(epicId);
        verify(userStoryRepository).save(userStory);
    }
}
