package org.example.scrumproject.service;

import org.example.scrumproject.dto.backlog.ProductBacklogDetailsDto;
import org.example.scrumproject.dto.backlog.ProductBacklogResponseDto;

public interface ProductBacklogService {
    ProductBacklogResponseDto getProductBacklog(Long projectId);
    ProductBacklogDetailsDto getProductBacklogDetails(Long projectId);
}
