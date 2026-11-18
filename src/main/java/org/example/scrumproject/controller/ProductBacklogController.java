package org.example.scrumproject.controller;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.backlog.ProductBacklogDetailsDto;
import org.example.scrumproject.dto.backlog.ProductBacklogResponseDto;
import org.example.scrumproject.service.ProductBacklogService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects/{projectId}/productbacklog")
@PreAuthorize("@projectSecurity.isMember(#projectId)")
@RequiredArgsConstructor
public class ProductBacklogController {

    private final ProductBacklogService productBacklogService;

    @GetMapping
    public ResponseEntity<ProductBacklogResponseDto> getProductBacklog(@PathVariable("projectId") Long projectId) {
        return ResponseEntity.ok(productBacklogService.getProductBacklog(projectId));
    }

    @GetMapping("/details")
    public ResponseEntity<ProductBacklogDetailsDto> getProductBacklogDetails(@PathVariable("projectId") Long projectId) {
        return ResponseEntity.ok(productBacklogService.getProductBacklogDetails(projectId));
    }
}
