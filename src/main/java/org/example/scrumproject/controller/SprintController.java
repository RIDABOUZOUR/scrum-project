package org.example.scrumproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.sprint.SprintRequestDto;
import org.example.scrumproject.dto.sprint.SprintResponseDto;
import org.example.scrumproject.service.SprintService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/sprints")
@RequiredArgsConstructor
public class SprintController {

    private final SprintService sprintService;

    @PostMapping
    public ResponseEntity<SprintResponseDto> createSprint(
            @PathVariable("projectId") Long projectId,
            @Valid @RequestBody SprintRequestDto dto) {
        return new ResponseEntity<>(sprintService.createSprint(projectId, dto), HttpStatus.CREATED);
    }

    @PostMapping("/{sprintId}/start")
    public ResponseEntity<SprintResponseDto> startSprint(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId) {
        return ResponseEntity.ok(sprintService.startSprint(sprintId));
    }

    @PostMapping("/{sprintId}/complete")
    public ResponseEntity<SprintResponseDto> completeSprint(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId) {
        return ResponseEntity.ok(sprintService.completeSprint(sprintId));
    }

    @PostMapping("/{sprintId}/stories/{storyId}")
    public ResponseEntity<SprintResponseDto> addStoryToSprint(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId,
            @PathVariable("storyId") Long storyId) {
        return ResponseEntity.ok(sprintService.addStoryToSprint(sprintId, storyId));
    }

    @GetMapping("/{sprintId}")
    public ResponseEntity<SprintResponseDto> getSprint(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId) {
        return ResponseEntity.ok(sprintService.getSprint(sprintId));
    }

    @GetMapping
    public ResponseEntity<List<SprintResponseDto>> getSprintsByProject(
            @PathVariable("projectId") Long projectId) {
        return ResponseEntity.ok(sprintService.getSprintsByProject(projectId));
    }

    @PutMapping("/{sprintId}")
    public ResponseEntity<SprintResponseDto> updateSprint(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId,
            @Valid @RequestBody SprintRequestDto dto) {
        return ResponseEntity.ok(sprintService.updateSprint(sprintId, dto));
    }

    @DeleteMapping("/{sprintId}")
    public ResponseEntity<Void> deleteSprint(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId) {
        sprintService.deleteSprint(sprintId);
        return ResponseEntity.noContent().build();
    }
}
