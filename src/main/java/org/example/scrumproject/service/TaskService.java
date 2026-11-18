package org.example.scrumproject.service;

import org.example.scrumproject.dto.task.TaskRequestDto;
import org.example.scrumproject.dto.task.TaskResponseDto;

import java.util.List;

public interface TaskService {
    TaskResponseDto createTask(Long projectId, Long userStoryId, TaskRequestDto dto);
    TaskResponseDto getTaskById(Long projectId, Long userStoryId, Long taskId);
    List<TaskResponseDto> getTasksByUserStoryId(Long projectId, Long userStoryId);
    TaskResponseDto updateTask(Long projectId, Long userStoryId, Long taskId, TaskRequestDto dto);
    void deleteTask(Long projectId, Long userStoryId, Long taskId);
    List<TaskResponseDto> getTasksForUser(Long userId);
}
