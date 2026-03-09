package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.backlog.ProductBacklogDetailsDto;
import org.example.scrumproject.dto.backlog.ProductBacklogResponseDto;
import org.example.scrumproject.entity.ProductBacklog;
import org.example.scrumproject.entity.Project;
import org.example.scrumproject.exception.ProductBacklogNotFoundException;
import org.example.scrumproject.mapper.ProductBacklogMapper;
import org.example.scrumproject.repository.ProductBacklogRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductBacklogServiceImpl implements ProductBacklogService {

    private final ProductBacklogRepository productBacklogRepository;
    private final ProductBacklogMapper mapper;

    @Lazy
    private final ProductBacklogService self;

    @Override
    @Transactional(readOnly = true)
    public ProductBacklogResponseDto getProductBacklog(Long projectId) {
        return mapper.toResponseDto(findBacklogByProjectId(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductBacklogDetailsDto getProductBacklogDetails(Long projectId) {
        return mapper.toDetailsDto(findBacklogByProjectId(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductBacklog findEntityByProjectId(Long projectId) {
        return productBacklogRepository.findByProjectId(projectId)
                .orElseThrow(() -> new ProductBacklogNotFoundException("Product Backlog not found for project id: " + projectId));
    }

    @Override
    public void createProductBacklog(Project project) {
        ProductBacklog backlog = new ProductBacklog();
        backlog.setProject(project);
        productBacklogRepository.save(backlog);
    }

    private ProductBacklog findBacklogByProjectId(Long projectId) {
        return self.findEntityByProjectId(projectId);
    }
}
