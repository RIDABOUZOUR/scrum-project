package org.example.scrumproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.task.TaskResponseDto;
import org.example.scrumproject.dto.user.ChangePasswordRequest;
import org.example.scrumproject.dto.user.UserDetailsDto;
import org.example.scrumproject.dto.user.UserRequestDto;
import org.example.scrumproject.dto.user.UserResponseDto;
import org.example.scrumproject.dto.user.UserSummaryDto;
import org.example.scrumproject.entity.User;
import org.example.scrumproject.security.ProjectSecurity;
import org.example.scrumproject.security.RefreshCookieFactory;
import org.example.scrumproject.security.RefreshTokenService;
import org.example.scrumproject.service.TaskService;
import org.example.scrumproject.service.UserService;
import org.example.scrumproject.validation.OnCreate;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService service;
    private final TaskService taskService;
    private final ProjectSecurity projectSecurity;
    private final RefreshTokenService refreshTokenService;
    private final RefreshCookieFactory refreshCookies;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDto> createUser(@Validated(OnCreate.class) @RequestBody UserRequestDto userRequestDto) {
        UserResponseDto userResponseDto = service.addUser(userRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(userResponseDto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Long id) {
        service.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @projectSecurity.isSelf(#id)")
    public ResponseEntity<UserResponseDto> updateUser(
            @PathVariable("id") Long id,
            @Valid @RequestBody UserRequestDto dto) {

        // Users change their own password through PUT /api/users/me/password, which checks the current one.
        if (dto.getPassword() != null && !dto.getPassword().isBlank() && !projectSecurity.isAdmin()) {
            throw new IllegalArgumentException("Use PUT /api/users/me/password to change your password");
        }
        UserResponseDto response = service.updateUser(id, dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponseDTO<UserResponseDto>> getAllUsers(Pageable pageable) {
        return ResponseEntity.ok(service.getAllUsers(pageable));
    }

    /** Id + username of every user, used to pick project members. Exposes no email. */
    @GetMapping("/directory")
    public ResponseEntity<List<UserSummaryDto>> getDirectory() {
        return ResponseEntity.ok(service.getDirectory());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @projectSecurity.isSelf(#id)")
    public ResponseEntity<UserDetailsDto> getUser(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.getUser(id));
    }

    @PutMapping("/me/password")
    public ResponseEntity<Void> changeMyPassword(@Valid @RequestBody ChangePasswordRequest request,
                                                 Authentication authentication) {
        service.changePassword(authentication.getName(), request.currentPassword(), request.newPassword());
        // Every session was revoked; keep this one alive with a new refresh token
        User user = service.findEntityByUsername(authentication.getName());
        String refreshToken = refreshTokenService.issue(user).rawToken();
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, refreshCookies.create(refreshToken).toString())
                .build();
    }

    @GetMapping("/me/tasks")
    public ResponseEntity<List<TaskResponseDto>> getMyTasks(Authentication authentication) {
        User user = service.findEntityByUsername(authentication.getName());
        return ResponseEntity.ok(taskService.getTasksForUser(user.getId()));
    }
}
