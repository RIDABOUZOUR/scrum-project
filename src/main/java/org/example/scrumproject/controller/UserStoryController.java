package org.example.scrumproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.userstory.UserStoryRequestDto;
import org.example.scrumproject.dto.userstory.UserStoryResponseDto;
import org.example.scrumproject.dto.userstory.UserStoryStatusUpdateDto;
import org.example.scrumproject.service.UserStoryService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Read and update: any project member (developers move stories on the sprint board).
 * Create and delete: PRODUCT_OWNER or SCRUM_MASTER.
 */
@RestController
@RequestMapping("/api/projects/{projectId}/productbacklog/userstories")
@RequiredArgsConstructor
@PreAuthorize("@projectSecurity.isMember(#projectId)")
public class UserStoryController {

    private final UserStoryService userStoryService;

    @PostMapping
    @PreAuthorize("@projectSecurity.hasAnyRole(#projectId, 'PRODUCT_OWNER', 'SCRUM_MASTER')")
    public ResponseEntity<UserStoryResponseDto> createUserStory(@PathVariable("projectId") Long projectId, @Valid @RequestBody UserStoryRequestDto dto) {
        return ResponseEntity.ok(userStoryService.createUserStory(projectId, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserStoryResponseDto> getUserStory(@PathVariable("projectId") Long projectId, @PathVariable("id") Long id) {
        return ResponseEntity.ok(userStoryService.getUserStory(projectId, id));
    }

    /** Updates the story. An absent epicId detaches it from its epic; an absent status or priority is kept. */
    @PutMapping("/{id}")
    public ResponseEntity<UserStoryResponseDto> updateUserStory(@PathVariable("projectId") Long projectId, @PathVariable("id") Long id,
                                                                @Valid @RequestBody UserStoryRequestDto dto) {
        return ResponseEntity.ok(userStoryService.updateUserStory(projectId, id, dto));
    }

    /** Changes only the status (used by the sprint board). */
    @PatchMapping("/{id}/status")
    public ResponseEntity<UserStoryResponseDto> updateUserStoryStatus(@PathVariable("projectId") Long projectId, @PathVariable("id") Long id,
                                                                      @Valid @RequestBody UserStoryStatusUpdateDto dto) {
        return ResponseEntity.ok(userStoryService.updateStatus(projectId, id, dto.status()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@projectSecurity.hasAnyRole(#projectId, 'PRODUCT_OWNER', 'SCRUM_MASTER')")
    public ResponseEntity<Void> deleteUserStory(@PathVariable("projectId") Long projectId, @PathVariable("id") Long id) {
        userStoryService.deleteUserStory(projectId, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<UserStoryResponseDto>> getAllUserStories(@PathVariable("projectId") Long projectId, Pageable pageable) {
        return ResponseEntity.ok(userStoryService.getAllUserStoriesByProject(projectId, pageable));
    }
}
