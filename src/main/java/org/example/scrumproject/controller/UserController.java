package org.example.scrumproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.task.TaskResponseDto;
import org.example.scrumproject.dto.user.UserDetailsDto;
import org.example.scrumproject.dto.user.UserRequestDto;
import org.example.scrumproject.dto.user.UserResponseDto;
import org.example.scrumproject.service.TaskService;
import org.example.scrumproject.service.UserService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService service;
    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserRequestDto userRequestDto) {
        UserResponseDto userResponseDto = service.addUser(userRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(userResponseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Long id) {
        service.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(
            @PathVariable("id") Long id,
            @Valid @RequestBody UserRequestDto dto) {

        UserResponseDto response = service.updateUser(id, dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<UserResponseDto>> getAllUsers(Pageable pageable) {
        return ResponseEntity.ok(service.getAllUsers(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDetailsDto> getUser(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.getUser(id));
    }

    @GetMapping("/me/tasks")
    public ResponseEntity<List<TaskResponseDto>> getMyTasks() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        org.example.scrumproject.entity.User user = service.findEntityByUsername(username);
        return ResponseEntity.ok(taskService.getTasksForUser(user.getId()));
    }
}
