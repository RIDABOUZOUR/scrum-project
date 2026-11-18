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
    private final org.example.scrumproject.repository.UserRepository userRepository;
    private final org.example.scrumproject.repository.ProjectMembershipRepository projectMembershipRepository;

    @Lazy
    private final ProjectService self;

    @Override
    public ProjectResponseDto addProject(ProjectRequestDTO projectRequestDTO, String creatorUsername) {
        org.example.scrumproject.entity.User creator = userRepository.findByUsername(creatorUsername)
                .orElseThrow(() -> new org.example.scrumproject.exception.UserNotFoundException("User not found with username: " + creatorUsername));

        Project project = mapper.toEntity(projectRequestDTO);
        Project savedProject = projectRepository.save(project);

        productBacklogService.createProductBacklog(savedProject);

        // The creator owns the project: without this membership nobody but an admin could access it.
        projectMembershipRepository.save(org.example.scrumproject.entity.ProjectMembership.builder()
                .project(savedProject)
                .user(creator)
                .roles(new java.util.HashSet<>(java.util.Set.of(org.example.scrumproject.enums.Role.PRODUCT_OWNER)))
                .build());

        return mapper.toResponseDto(savedProject);
    }

    @Override
    public void addMemberToProject(Long projectId, org.example.scrumproject.dto.membership.AddMemberRequestDto request) {
        Project project = self.findEntityById(projectId);
        org.example.scrumproject.entity.User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new org.example.scrumproject.exception.UserNotFoundException("User not found with id: " + request.getUserId()));

        org.example.scrumproject.entity.ProjectMembership membership = projectMembershipRepository
                .findByProjectIdAndUserId(projectId, request.getUserId())
                .orElse(org.example.scrumproject.entity.ProjectMembership.builder()
                        .project(project)
                        .user(user)
                        .roles(new java.util.HashSet<>())
                        .build());

        membership.getRoles().addAll(request.getRoles());
        projectMembershipRepository.save(membership);
    }

    @Override
    public void updateMemberRoles(Long projectId, Long userId, org.example.scrumproject.dto.membership.UpdateMemberRequestDto request) {
        self.findEntityById(projectId);
        org.example.scrumproject.entity.ProjectMembership membership = projectMembershipRepository
                .findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new org.example.scrumproject.exception.MemberNotFoundException("Membership not found for project " + projectId + " and user " + userId));

        membership.getRoles().clear();
        membership.getRoles().addAll(request.getRoles());
        projectMembershipRepository.save(membership);
    }

    @Override
    public void removeMemberFromProject(Long projectId, Long userId) {
        self.findEntityById(projectId);
        org.example.scrumproject.entity.ProjectMembership membership = projectMembershipRepository
                .findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new org.example.scrumproject.exception.MemberNotFoundException("Membership not found for project " + projectId + " and user " + userId));

        projectMembershipRepository.delete(membership);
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
        return toPageResponse(projectRepository.findAll(pageable));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<ProjectResponseDto> getProjectsForUser(String username, Pageable pageable) {
        return toPageResponse(projectRepository.findDistinctByMembershipsUserUsername(username, pageable));
    }

    private PageResponseDTO<ProjectResponseDto> toPageResponse(Page<Project> page) {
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
