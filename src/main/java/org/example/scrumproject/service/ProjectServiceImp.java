package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.project.ProjectDetailsDto;
import org.example.scrumproject.dto.project.ProjectRequestDTO;
import org.example.scrumproject.dto.project.ProjectResponseDto;
import org.example.scrumproject.entity.ProductBacklog;
import org.example.scrumproject.entity.Project;
import org.example.scrumproject.exception.ProjectNotFoundException;
import org.example.scrumproject.mapper.ProjectMapper;
import org.example.scrumproject.repository.ProjectRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectServiceImp implements ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMapper mapper;
    private final org.example.scrumproject.repository.ProductBacklogRepository productBacklogRepository;

    @Override
    public ProjectResponseDto addProject(ProjectRequestDTO projectRequestDTO) {
        Project project = mapper.toEntity(projectRequestDTO);
        Project savedProject = projectRepository.save(project);
        
        ProductBacklog backlog = new ProductBacklog();
        backlog.setProject(savedProject);
        productBacklogRepository.save(backlog);
        
        return mapper.toResponseDto(savedProject);
    }

    @Override
    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ProjectNotFoundException("Project not found with id: " + id);
        }
        projectRepository.deleteById(id);
    }

    @Override
    public ProjectResponseDto updateProject(Long id, ProjectRequestDTO dto) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with id: " + id));
        mapper.updateProjectFromDto(dto, project);
        Project savedProject = projectRepository.save(project);
        return mapper.toResponseDto(savedProject);
    }

    @Override
    public PageResponseDTO<ProjectResponseDto> getAllProjects(Pageable pageable) {
        Page<Project> page = projectRepository.findAll(pageable);
        PageResponseDTO<ProjectResponseDto> response = new PageResponseDTO<>();
        response.setContent(
                page.getContent().stream()
                        .map(mapper::toResponseDto)
                        .toList()
        );
        response.setPage(page.getNumber());
        response.setSize(page.getSize());
        response.setTotalElements(page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        return response;
    }

    @Override
    public ProjectDetailsDto getProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(()-> new ProjectNotFoundException("Project not found with id: " + id));
        return mapper.toProjectDetailsDto(project);
    }
}
