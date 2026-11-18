package org.example.scrumproject.controller;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.sprint.SprintBacklogResponseDto;
import org.example.scrumproject.service.SprintBacklogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects/{projectId}/sprints/{sprintId}/backlog")
@RequiredArgsConstructor
public class SprintBacklogController {

    private final SprintBacklogService sprintBacklogService;

    @GetMapping
    public ResponseEntity<SprintBacklogResponseDto> getSprintBacklog(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId) {
        return ResponseEntity.ok(sprintBacklogService.getSprintBacklog(sprintId));
    }

    @PostMapping("/stories/{storyId}")
    public ResponseEntity<SprintBacklogResponseDto> addStoryToBacklog(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId,
            @PathVariable("storyId") Long storyId) {
        return ResponseEntity.ok(sprintBacklogService.addStoryToBacklog(sprintId, storyId));
    }

    @DeleteMapping("/stories/{storyId}")
    public ResponseEntity<SprintBacklogResponseDto> removeStoryFromBacklog(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId,
            @PathVariable("storyId") Long storyId) {
        return ResponseEntity.ok(sprintBacklogService.removeStoryFromBacklog(sprintId, storyId));
    }
}
