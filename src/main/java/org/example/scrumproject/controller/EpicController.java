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
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects/{projectId}/productbacklog/epics")
@RequiredArgsConstructor
public class EpicController {

    private final EpicService epicService;

    @PostMapping
    public ResponseEntity<EpicResponseDto> createEpic(@PathVariable("projectId") Long projectId, @Valid @RequestBody EpicRequestDto dto) {
        return ResponseEntity.ok(epicService.createEpic(projectId, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EpicDetailsDto> getEpic(@PathVariable("id") Long id) {
        return ResponseEntity.ok(epicService.getEpic(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEpic(@PathVariable("id") Long id) {
        epicService.deleteEpic(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<EpicResponseDto> updateEpic(@PathVariable("id") Long id, @Valid @RequestBody EpicRequestDto dto) {
        return ResponseEntity.ok(epicService.updateEpic(id, dto));
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<EpicResponseDto>> getAllEpics(@PathVariable("projectId") Long projectId, Pageable pageable) {
        return ResponseEntity.ok(epicService.getAllEpicsByProject(projectId, pageable));
    }
}
