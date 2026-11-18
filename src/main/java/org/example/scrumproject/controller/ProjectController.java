package org.example.scrumproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.membership.AddMemberRequestDto;
import org.example.scrumproject.dto.membership.UpdateMemberRequestDto;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.project.ProjectDetailsDto;
import org.example.scrumproject.dto.project.ProjectRequestDTO;
import org.example.scrumproject.dto.project.ProjectResponseDto;
import org.example.scrumproject.security.ProjectSecurity;
import org.example.scrumproject.service.ProjectService;
import org.example.scrumproject.validation.OnCreate;
import org.springframework.validation.annotation.Validated;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectService service;
    private final ProjectSecurity projectSecurity;

    /** Any authenticated user may create a project; they become its PRODUCT_OWNER. */
    @PostMapping
    public ResponseEntity<ProjectResponseDto> createProject(
            @Validated(OnCreate.class) @RequestBody ProjectRequestDTO projectRequestDTO,
            Authentication authentication) {
        ProjectResponseDto projectResponseDto = service.addProject(projectRequestDTO, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(projectResponseDto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@projectSecurity.hasAnyRole(#id, 'PRODUCT_OWNER')")
    public ResponseEntity<Void> deleteProject(@PathVariable("id") Long id){
        service.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("@projectSecurity.hasAnyRole(#id, 'PRODUCT_OWNER')")
    public ResponseEntity<ProjectResponseDto> updateProject(
            @PathVariable("id") Long id,
            @Valid @RequestBody ProjectRequestDTO dto) {

        ProjectResponseDto response = service.updateProject(id, dto);
        return ResponseEntity.ok(response);
    }

    /** Admins see every project; other users only the projects they are a member of. */
    @GetMapping
    public ResponseEntity<PageResponseDTO<ProjectResponseDto>> getAllProjects(Pageable pageable, Authentication authentication) {
        if (projectSecurity.isAdmin()) {
            return ResponseEntity.ok(service.getAllProjects(pageable));
        }
        return ResponseEntity.ok(service.getProjectsForUser(authentication.getName(), pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@projectSecurity.isMember(#id)")
    public ResponseEntity<ProjectDetailsDto> getProject(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.getProject(id));
    }

    @PostMapping("/{projectId}/members")
    @PreAuthorize("@projectSecurity.hasAnyRole(#projectId, 'PRODUCT_OWNER', 'SCRUM_MASTER')")
    public ResponseEntity<Void> addMemberToProject(
            @PathVariable("projectId") Long projectId,
            @Valid @RequestBody AddMemberRequestDto request) {
        service.addMemberToProject(projectId, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/{projectId}/members/{userId}")
    @PreAuthorize("@projectSecurity.hasAnyRole(#projectId, 'PRODUCT_OWNER', 'SCRUM_MASTER')")
    public ResponseEntity<Void> updateMemberRoles(
            @PathVariable("projectId") Long projectId,
            @PathVariable("userId") Long userId,
            @Valid @RequestBody UpdateMemberRequestDto request) {
        service.updateMemberRoles(projectId, userId, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{projectId}/members/{userId}")
    @PreAuthorize("@projectSecurity.hasAnyRole(#projectId, 'PRODUCT_OWNER', 'SCRUM_MASTER')")
    public ResponseEntity<Void> removeMemberFromProject(
            @PathVariable("projectId") Long projectId,
            @PathVariable("userId") Long userId) {
        service.removeMemberFromProject(projectId, userId);
        return ResponseEntity.noContent().build();
    }
}
