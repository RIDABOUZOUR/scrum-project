package org.example.scrumproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.task.TaskRequestDto;
import org.example.scrumproject.dto.task.TaskResponseDto;
import org.example.scrumproject.service.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/productbacklog/userstories/{userStoryId}/tasks")
@PreAuthorize("@projectSecurity.isMember(#projectId)")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskResponseDto> createTask(
            @PathVariable("projectId") Long projectId,
            @PathVariable("userStoryId") Long userStoryId,
            @Valid @RequestBody TaskRequestDto dto) {
        return new ResponseEntity<>(taskService.createTask(projectId, userStoryId, dto), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<TaskResponseDto>> getTasksByUserStoryId(
            @PathVariable("projectId") Long projectId,
            @PathVariable("userStoryId") Long userStoryId) {
        return ResponseEntity.ok(taskService.getTasksByUserStoryId(projectId, userStoryId));
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<TaskResponseDto> getTaskById(
            @PathVariable("projectId") Long projectId,
            @PathVariable("userStoryId") Long userStoryId,
            @PathVariable("taskId") Long taskId) {
        return ResponseEntity.ok(taskService.getTaskById(projectId, userStoryId, taskId));
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponseDto> updateTask(
            @PathVariable("projectId") Long projectId,
            @PathVariable("userStoryId") Long userStoryId,
            @PathVariable("taskId") Long taskId,
            @Valid @RequestBody TaskRequestDto dto) {
        return ResponseEntity.ok(taskService.updateTask(projectId, userStoryId, taskId, dto));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable("projectId") Long projectId,
            @PathVariable("userStoryId") Long userStoryId,
            @PathVariable("taskId") Long taskId) {
        taskService.deleteTask(projectId, userStoryId, taskId);
        return ResponseEntity.noContent().build();
    }
}
