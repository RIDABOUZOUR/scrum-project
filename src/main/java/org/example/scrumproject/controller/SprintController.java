package org.example.scrumproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.sprint.SprintRequestDto;
import org.example.scrumproject.dto.sprint.SprintResponseDto;
import org.example.scrumproject.service.SprintService;
import org.example.scrumproject.validation.OnCreate;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Read: any project member. Sprint management: PRODUCT_OWNER or SCRUM_MASTER. */
@RestController
@RequestMapping("/api/projects/{projectId}/sprints")
@RequiredArgsConstructor
@PreAuthorize("@projectSecurity.isMember(#projectId)")
public class SprintController {

    private static final String CAN_MANAGE = "@projectSecurity.hasAnyRole(#projectId, 'PRODUCT_OWNER', 'SCRUM_MASTER')";

    private final SprintService sprintService;

    @PostMapping
    @PreAuthorize(CAN_MANAGE)
    public ResponseEntity<SprintResponseDto> createSprint(
            @PathVariable("projectId") Long projectId,
            @Validated(OnCreate.class) @RequestBody SprintRequestDto dto) {
        return new ResponseEntity<>(sprintService.createSprint(projectId, dto), HttpStatus.CREATED);
    }

    @PostMapping("/{sprintId}/start")
    @PreAuthorize(CAN_MANAGE)
    public ResponseEntity<SprintResponseDto> startSprint(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId) {
        return ResponseEntity.ok(sprintService.startSprint(projectId, sprintId));
    }

    @PostMapping("/{sprintId}/complete")
    @PreAuthorize(CAN_MANAGE)
    public ResponseEntity<SprintResponseDto> completeSprint(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId) {
        return ResponseEntity.ok(sprintService.completeSprint(projectId, sprintId));
    }

    @GetMapping("/{sprintId}")
    public ResponseEntity<SprintResponseDto> getSprint(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId) {
        return ResponseEntity.ok(sprintService.getSprint(projectId, sprintId));
    }

    @GetMapping
    public ResponseEntity<List<SprintResponseDto>> getSprintsByProject(
            @PathVariable("projectId") Long projectId) {
        return ResponseEntity.ok(sprintService.getSprintsByProject(projectId));
    }

    @PutMapping("/{sprintId}")
    @PreAuthorize(CAN_MANAGE)
    public ResponseEntity<SprintResponseDto> updateSprint(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId,
            @Valid @RequestBody SprintRequestDto dto) {
        return ResponseEntity.ok(sprintService.updateSprint(projectId, sprintId, dto));
    }

    @DeleteMapping("/{sprintId}")
    @PreAuthorize(CAN_MANAGE)
    public ResponseEntity<Void> deleteSprint(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId) {
        sprintService.deleteSprint(projectId, sprintId);
        return ResponseEntity.noContent().build();
    }
}
