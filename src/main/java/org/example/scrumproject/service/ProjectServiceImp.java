package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.project.ProjectDetailsDto;
import org.example.scrumproject.dto.project.ProjectRequestDTO;
import org.example.scrumproject.dto.project.ProjectResponseDto;
import org.example.scrumproject.entity.Project;
import org.example.scrumproject.exception.ProjectNotFoundException;
import org.example.scrumproject.mapper.ProjectMapper;
import org.example.scrumproject.repository.ProjectRepository;
import org.springframework.context.annotation.Lazy;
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
    private final ProductBacklogService productBacklogService;

    @Lazy
    private final ProjectService self;

    @Override
    public ProjectResponseDto addProject(ProjectRequestDTO projectRequestDTO) {
        Project project = mapper.toEntity(projectRequestDTO);
        Project savedProject = projectRepository.save(project);
        
        productBacklogService.createProductBacklog(savedProject);
        
        return mapper.toResponseDto(savedProject);
    }

    @Override
    public void deleteProject(Long id) {
        Project project = self.findEntityById(id);
        projectRepository.delete(project);
    }

    @Override
    public ProjectResponseDto updateProject(Long id, ProjectRequestDTO dto) {
        Project project = self.findEntityById(id);
        mapper.updateProjectFromDto(dto, project);
        Project savedProject = projectRepository.save(project);
        return mapper.toResponseDto(savedProject);
    }

    @Override
    @Transactional(readOnly = true)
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
    @Transactional(readOnly = true)
    public ProjectDetailsDto getProject(Long id) {
        return mapper.toProjectDetailsDto(self.findEntityById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public org.example.scrumproject.entity.Project findEntityById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with id: " + id));
    }
}
