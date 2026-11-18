package org.example.scrumproject.service;

import org.example.scrumproject.dto.backlog.ProductBacklogDetailsDto;
import org.example.scrumproject.dto.backlog.ProductBacklogResponseDto;
import org.example.scrumproject.entity.ProductBacklog;
import org.example.scrumproject.entity.Project;

public interface ProductBacklogService {
    ProductBacklogResponseDto getProductBacklog(Long projectId);
    ProductBacklogDetailsDto getProductBacklogDetails(Long projectId);
    ProductBacklog findEntityByProjectId(Long projectId);
    void createProductBacklog(Project project);
}
