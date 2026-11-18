package org.example.scrumproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.epic.EpicDetailsDto;
import org.example.scrumproject.dto.epic.EpicRequestDto;
import org.example.scrumproject.dto.epic.EpicResponseDto;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.service.EpicService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Read: any project member. Write: PRODUCT_OWNER or SCRUM_MASTER. */
@RestController
@RequestMapping("/api/projects/{projectId}/productbacklog/epics")
@RequiredArgsConstructor
@PreAuthorize("@projectSecurity.isMember(#projectId)")
public class EpicController {

    private final EpicService epicService;

    @PostMapping
    @PreAuthorize("@projectSecurity.hasAnyRole(#projectId, 'PRODUCT_OWNER', 'SCRUM_MASTER')")
    public ResponseEntity<EpicResponseDto> createEpic(@PathVariable("projectId") Long projectId, @Valid @RequestBody EpicRequestDto dto) {
        return ResponseEntity.ok(epicService.createEpic(projectId, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EpicDetailsDto> getEpic(@PathVariable("projectId") Long projectId, @PathVariable("id") Long id) {
        return ResponseEntity.ok(epicService.getEpic(projectId, id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@projectSecurity.hasAnyRole(#projectId, 'PRODUCT_OWNER', 'SCRUM_MASTER')")
    public ResponseEntity<Void> deleteEpic(@PathVariable("projectId") Long projectId, @PathVariable("id") Long id) {
        epicService.deleteEpic(projectId, id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("@projectSecurity.hasAnyRole(#projectId, 'PRODUCT_OWNER', 'SCRUM_MASTER')")
    public ResponseEntity<EpicResponseDto> updateEpic(@PathVariable("projectId") Long projectId, @PathVariable("id") Long id,
                                                      @Valid @RequestBody EpicRequestDto dto) {
        return ResponseEntity.ok(epicService.updateEpic(projectId, id, dto));
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<EpicResponseDto>> getAllEpics(@PathVariable("projectId") Long projectId, Pageable pageable) {
        return ResponseEntity.ok(epicService.getAllEpicsByProject(projectId, pageable));
    }
}
