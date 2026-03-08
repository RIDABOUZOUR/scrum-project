package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.backlog.ProductBacklogDetailsDto;
import org.example.scrumproject.dto.backlog.ProductBacklogResponseDto;
import org.example.scrumproject.entity.ProductBacklog;
import org.example.scrumproject.exception.ProductBacklogNotFoundException;
import org.example.scrumproject.mapper.ProductBacklogMapper;
import org.example.scrumproject.repository.ProductBacklogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductBacklogServiceImpl implements ProductBacklogService {

    private final ProductBacklogRepository productBacklogRepository;
    private final ProductBacklogMapper mapper;

    @Override
    public ProductBacklogResponseDto getProductBacklog(Long projectId) {
        ProductBacklog backlog = productBacklogRepository.findByProjectId(projectId)
                .orElseThrow(() -> new ProductBacklogNotFoundException("Product Backlog not found for project id: " + projectId));
        return mapper.toResponseDto(backlog);
    }

    @Override
    public ProductBacklogDetailsDto getProductBacklogDetails(Long projectId) {
        ProductBacklog backlog = productBacklogRepository.findByProjectId(projectId)
                .orElseThrow(() -> new ProductBacklogNotFoundException("Product Backlog not found for project id: " + projectId));
        return mapper.toDetailsDto(backlog);
    }
}
