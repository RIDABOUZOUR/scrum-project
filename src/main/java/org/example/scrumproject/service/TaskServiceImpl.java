package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.task.TaskRequestDto;
import org.example.scrumproject.dto.task.TaskResponseDto;
import org.example.scrumproject.entity.Task;
import org.example.scrumproject.entity.User;
import org.example.scrumproject.entity.UserStory;
import org.example.scrumproject.enums.Status;
import org.example.scrumproject.exception.TaskNotFoundException;
import org.example.scrumproject.mapper.TaskMapper;
import org.example.scrumproject.repository.ProjectMembershipRepository;
import org.example.scrumproject.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserStoryService userStoryService;
    private final UserService userService;
    private final TaskMapper taskMapper;
    private final ProjectMembershipRepository projectMembershipRepository;

    @Override
    public TaskResponseDto createTask(Long projectId, Long userStoryId, TaskRequestDto dto) {
        UserStory userStory = validateUserStoryInProject(projectId, userStoryId);

        Task task = taskMapper.toEntity(dto);
        task.setUserStory(userStory);
        
        if (task.getStatus() == null) {
            task.setStatus(Status.TODO);
        }
        
        if (dto.getAssignedUserId() != null) {
            task.setAssignedUser(findAssignableUser(projectId, dto.getAssignedUserId()));
        }

        return taskMapper.toResponseDto(taskRepository.save(task));
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponseDto getTaskById(Long projectId, Long userStoryId, Long taskId) {
        Task task = validateTaskOwnership(projectId, userStoryId, taskId);
        return taskMapper.toResponseDto(task);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDto> getTasksByUserStoryId(Long projectId, Long userStoryId) {
        validateUserStoryInProject(projectId, userStoryId);
        return taskRepository.findByUserStoryId(userStoryId).stream()
                .map(taskMapper::toResponseDto)
                .toList();
    }

    @Override
    public TaskResponseDto updateTask(Long projectId, Long userStoryId, Long taskId, TaskRequestDto dto) {
        Task task = validateTaskOwnership(projectId, userStoryId, taskId);

        taskMapper.updateTaskFromDto(dto, task);

        if (dto.getAssignedUserId() != null) {
            task.setAssignedUser(findAssignableUser(projectId, dto.getAssignedUserId()));
        } else {
            task.setAssignedUser(null);
        }

        return taskMapper.toResponseDto(taskRepository.save(task));
    }

    @Override
    public void deleteTask(Long projectId, Long userStoryId, Long taskId) {
        Task task = validateTaskOwnership(projectId, userStoryId, taskId);
        taskRepository.delete(task);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDto> getTasksForUser(Long userId) {
        return taskRepository.findByAssignedUserId(userId).stream()
                .map(taskMapper::toResponseDto)
                .toList();
    }

    private UserStory validateUserStoryInProject(Long projectId, Long userStoryId) {
        return userStoryService.findEntityInProject(projectId, userStoryId);
    }

    /** Tasks may only be assigned to members of the project. */
    private User findAssignableUser(Long projectId, Long userId) {
        User user = userService.findEntityById(userId);
        if (!projectMembershipRepository.existsByProjectIdAndUserId(projectId, userId)) {
            throw new IllegalArgumentException("User " + userId + " is not a member of project " + projectId);
        }
        return user;
    }

    private Task validateTaskOwnership(Long projectId, Long userStoryId, Long taskId) {
        validateUserStoryInProject(projectId, userStoryId);
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + taskId));
        
        if (!task.getUserStory().getId().equals(userStoryId)) {
            throw new TaskNotFoundException("Task " + taskId + " does not belong to user story " + userStoryId);
        }
        return task;
    }
}
