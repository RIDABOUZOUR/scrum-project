package org.example.scrumproject.controller;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.sprint.SprintBacklogResponseDto;
import org.example.scrumproject.service.SprintBacklogService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Read: any project member. Planning (add/remove stories): PRODUCT_OWNER or SCRUM_MASTER. */
@RestController
@RequestMapping("/api/projects/{projectId}/sprints/{sprintId}/backlog")
@RequiredArgsConstructor
@PreAuthorize("@projectSecurity.isMember(#projectId)")
public class SprintBacklogController {

    private static final String CAN_PLAN = "@projectSecurity.hasAnyRole(#projectId, 'PRODUCT_OWNER', 'SCRUM_MASTER')";

    private final SprintBacklogService sprintBacklogService;

    @GetMapping
    public ResponseEntity<SprintBacklogResponseDto> getSprintBacklog(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId) {
        return ResponseEntity.ok(sprintBacklogService.getSprintBacklog(projectId, sprintId));
    }

    @PostMapping("/stories/{storyId}")
    @PreAuthorize(CAN_PLAN)
    public ResponseEntity<SprintBacklogResponseDto> addStoryToBacklog(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId,
            @PathVariable("storyId") Long storyId) {
        return ResponseEntity.ok(sprintBacklogService.addStoryToBacklog(projectId, sprintId, storyId));
    }

    @DeleteMapping("/stories/{storyId}")
    @PreAuthorize(CAN_PLAN)
    public ResponseEntity<SprintBacklogResponseDto> removeStoryFromBacklog(
            @PathVariable("projectId") Long projectId,
            @PathVariable("sprintId") Long sprintId,
            @PathVariable("storyId") Long storyId) {
        return ResponseEntity.ok(sprintBacklogService.removeStoryFromBacklog(projectId, sprintId, storyId));
    }
}
