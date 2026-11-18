package org.example.scrumproject.service;

import org.example.scrumproject.dto.task.TaskRequestDto;
import org.example.scrumproject.dto.task.TaskResponseDto;
import org.example.scrumproject.entity.ProductBacklog;
import org.example.scrumproject.entity.Project;
import org.example.scrumproject.entity.Task;
import org.example.scrumproject.entity.User;
import org.example.scrumproject.entity.UserStory;
import org.example.scrumproject.enums.Status;
import org.example.scrumproject.exception.TaskNotFoundException;
import org.example.scrumproject.exception.UserStoryNotFoundException;
import org.example.scrumproject.mapper.TaskMapper;
import org.example.scrumproject.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.example.scrumproject.repository.ProjectMembershipRepository;

class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;
    @Mock
    private UserStoryService userStoryService;
    @Mock
    private UserService userService;
    @Mock
    private TaskMapper taskMapper;
    @Mock
    private ProjectMembershipRepository projectMembershipRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Project project;
    private ProductBacklog productBacklog;
    private UserStory userStory;
    private User user;
    private Task task;
    private TaskRequestDto requestDto;
    private TaskResponseDto responseDto;

    private final Long projectId = 1L;
    private final Long userStoryId = 1L;
    private final Long taskId = 1L;
    private final Long userId = 1L;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        project = new Project();
        project.setId(projectId);

        productBacklog = new ProductBacklog();
        productBacklog.setProject(project);

        userStory = new UserStory();
        userStory.setId(userStoryId);
        userStory.setProductBacklog(productBacklog);

        user = new User();
        user.setId(userId);
        user.setUsername("testuser");

        task = Task.builder()
                .id(taskId)
                .description("Test Task")
                .status(Status.TODO)
                .userStory(userStory)
                .build();

        requestDto = TaskRequestDto.builder()
                .description("Test Task")
                .status(Status.TODO)
                .assignedUserId(userId)
                .build();

        responseDto = TaskResponseDto.builder()
                .id(taskId)
                .description("Test Task")
                .status(Status.TODO)
                .userStoryId(userStoryId)
                .assignedUserId(userId)
                .build();
    }

    @Test
    void createTask_Success() {
        when(userStoryService.findEntityInProject(projectId, userStoryId)).thenReturn(userStory);
        when(userService.findEntityById(userId)).thenReturn(user);
        when(projectMembershipRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(true);
        when(taskMapper.toEntity(requestDto)).thenReturn(task);
        when(taskRepository.save(any(Task.class))).thenReturn(task);
        when(taskMapper.toResponseDto(task)).thenReturn(responseDto);

        TaskResponseDto result = taskService.createTask(projectId, userStoryId, requestDto);

        assertThat(result).isNotNull();
        assertThat(result.getDescription()).isEqualTo("Test Task");
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void createTask_WrongProject_ThrowsException() {
        when(userStoryService.findEntityInProject(2L, userStoryId))
                .thenThrow(new UserStoryNotFoundException("not in project"));

        assertThatThrownBy(() -> taskService.createTask(2L, userStoryId, requestDto))
                .isInstanceOf(UserStoryNotFoundException.class);
    }

    @Test
    void getTaskById_Success() {
        when(userStoryService.findEntityInProject(projectId, userStoryId)).thenReturn(userStory);
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(taskMapper.toResponseDto(task)).thenReturn(responseDto);

        TaskResponseDto result = taskService.getTaskById(projectId, userStoryId, taskId);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(taskId);
    }

    @Test
    void getTaskById_WrongUserStory_ThrowsException() {
        Long wrongUserStoryId = 2L;
        UserStory otherUserStory = new UserStory();
        otherUserStory.setId(wrongUserStoryId);
        otherUserStory.setProductBacklog(productBacklog); // Same project

        when(userStoryService.findEntityInProject(projectId, userStoryId)).thenReturn(userStory);
        when(userStoryService.findEntityInProject(projectId, wrongUserStoryId)).thenReturn(otherUserStory);
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        
        assertThatThrownBy(() -> taskService.getTaskById(projectId, wrongUserStoryId, taskId))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void updateTask_Success() {
        when(userStoryService.findEntityInProject(projectId, userStoryId)).thenReturn(userStory);
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(userService.findEntityById(userId)).thenReturn(user);
        when(projectMembershipRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(true);
        when(taskRepository.save(any(Task.class))).thenReturn(task);
        when(taskMapper.toResponseDto(task)).thenReturn(responseDto);

        TaskResponseDto result = taskService.updateTask(projectId, userStoryId, taskId, requestDto);

        assertThat(result).isNotNull();
        verify(taskMapper).updateTaskFromDto(requestDto, task);
        verify(taskRepository).save(task);
    }

    @Test
    void deleteTask_Success() {
        when(userStoryService.findEntityInProject(projectId, userStoryId)).thenReturn(userStory);
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));

        taskService.deleteTask(projectId, userStoryId, taskId);

        verify(taskRepository).delete(task);
    }

    @Test
    void createTask_AssigneeNotProjectMember_Rejected() {
        when(userStoryService.findEntityInProject(projectId, userStoryId)).thenReturn(userStory);
        when(userService.findEntityById(userId)).thenReturn(user);
        when(projectMembershipRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(false);
        when(taskMapper.toEntity(requestDto)).thenReturn(task);

        assertThatThrownBy(() -> taskService.createTask(projectId, userStoryId, requestDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not a member");
        verify(taskRepository, never()).save(any(Task.class));
    }
}
