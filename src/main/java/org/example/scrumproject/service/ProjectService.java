package org.example.scrumproject.service;

import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.project.ProjectDetailsDto;
import org.example.scrumproject.dto.project.ProjectRequestDTO;
import org.example.scrumproject.dto.project.ProjectResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProjectService {
        ProjectResponseDto addProject(ProjectRequestDTO projectRequestDTO);
        void deleteProject(Long id);
        ProjectResponseDto updateProject(Long id, ProjectRequestDTO dto);
        PageResponseDTO<ProjectResponseDto> getAllProjects(Pageable pageable);
        ProjectDetailsDto getProject(Long id);

}
