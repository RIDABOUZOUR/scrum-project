package org.example.scrumproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.userstory.UserStoryRequestDto;
import org.example.scrumproject.dto.userstory.UserStoryResponseDto;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.service.UserStoryService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects/{projectId}/productbacklog/userstories")
@RequiredArgsConstructor
public class UserStoryController {

    private final UserStoryService userStoryService;

    @PostMapping
    public ResponseEntity<UserStoryResponseDto> createUserStory(@PathVariable Long projectId, @Valid @RequestBody UserStoryRequestDto dto) {
        return ResponseEntity.ok(userStoryService.createUserStory(projectId, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserStoryResponseDto> getUserStory(@PathVariable Long id) {
        return ResponseEntity.ok(userStoryService.getUserStory(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserStoryResponseDto> updateUserStory(@PathVariable Long id, @Valid @RequestBody UserStoryRequestDto dto) {
        return ResponseEntity.ok(userStoryService.updateUserStory(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserStory(@PathVariable Long id) {
        userStoryService.deleteUserStory(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<UserStoryResponseDto>> getAllUserStories(@PathVariable Long projectId, Pageable pageable) {
        return ResponseEntity.ok(userStoryService.getAllUserStoriesByProject(projectId, pageable));
    }
}
