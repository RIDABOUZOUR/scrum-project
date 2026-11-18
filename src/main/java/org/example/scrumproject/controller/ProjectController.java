package org.example.scrumproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.membership.AddMemberRequestDto;
import org.example.scrumproject.dto.membership.UpdateMemberRequestDto;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.project.ProjectDetailsDto;
import org.example.scrumproject.dto.project.ProjectRequestDTO;
import org.example.scrumproject.dto.project.ProjectResponseDto;
import org.example.scrumproject.service.ProjectService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectService service;

    @PostMapping
    public ResponseEntity<ProjectResponseDto> creeateProject(@Valid @RequestBody ProjectRequestDTO projectRequestDTO){
        ProjectResponseDto projectResponseDto = service.addProject(projectRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(projectResponseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable("id") Long id){
        service.deleteProject(id);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDto> updateProject(
            @PathVariable("id") Long id,
            @Valid @RequestBody ProjectRequestDTO dto) {

        ProjectResponseDto response = service.updateProject(id, dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<ProjectResponseDto>> getAllProjects(Pageable pageable) {
        return ResponseEntity.ok(service.getAllProjects(pageable));
    }
    @GetMapping("/{id}")
    public ResponseEntity<ProjectDetailsDto> getProject(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.getProject(id));
    }

    @PostMapping("/{projectId}/members")
    public ResponseEntity<Void> addMemberToProject(
            @PathVariable("projectId") Long projectId,
            @Valid @RequestBody AddMemberRequestDto request) {
        service.addMemberToProject(projectId, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/{projectId}/members/{userId}")
    public ResponseEntity<Void> updateMemberRoles(
            @PathVariable("projectId") Long projectId,
            @PathVariable("userId") Long userId,
            @Valid @RequestBody UpdateMemberRequestDto request) {
        service.updateMemberRoles(projectId, userId, request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{projectId}/members/{userId}")
    public ResponseEntity<Void> removeMemberFromProject(
            @PathVariable("projectId") Long projectId,
            @PathVariable("userId") Long userId) {
        service.removeMemberFromProject(projectId, userId);
        return ResponseEntity.noContent().build();
    }
}
