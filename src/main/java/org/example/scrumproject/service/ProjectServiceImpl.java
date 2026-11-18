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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;
import java.util.Set;
import org.example.scrumproject.dto.membership.AddMemberRequestDto;
import org.example.scrumproject.dto.membership.UpdateMemberRequestDto;
import org.example.scrumproject.entity.ProjectMembership;
import org.example.scrumproject.entity.User;
import org.example.scrumproject.enums.Role;
import org.example.scrumproject.exception.MemberNotFoundException;
import org.example.scrumproject.exception.UserNotFoundException;
import org.example.scrumproject.repository.ProjectMembershipRepository;
import org.example.scrumproject.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMapper mapper;
    private final ProductBacklogService productBacklogService;
    private final UserRepository userRepository;
    private final ProjectMembershipRepository projectMembershipRepository;


    @Override
    public ProjectResponseDto addProject(ProjectRequestDTO projectRequestDTO, String creatorUsername) {
        User creator = userRepository.findByUsername(creatorUsername)
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + creatorUsername));

        Project project = mapper.toEntity(projectRequestDTO);
        Project savedProject = projectRepository.save(project);

        productBacklogService.createProductBacklog(savedProject);

        // The creator owns the project: without this membership nobody but an admin could access it.
        projectMembershipRepository.save(ProjectMembership.builder()
                .project(savedProject)
                .user(creator)
                .roles(new HashSet<>(Set.of(Role.PRODUCT_OWNER)))
                .build());

        return mapper.toResponseDto(savedProject);
    }

    @Override
    public void addMemberToProject(Long projectId, AddMemberRequestDto request) {
        Project project = findEntityById(projectId);
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + request.getUserId()));

        ProjectMembership membership = projectMembershipRepository
                .findByProjectIdAndUserId(projectId, request.getUserId())
                .orElse(ProjectMembership.builder()
                        .project(project)
                        .user(user)
                        .roles(new HashSet<>())
                        .build());

        membership.getRoles().addAll(request.getRoles());
        projectMembershipRepository.save(membership);
    }

    @Override
    public void updateMemberRoles(Long projectId, Long userId, UpdateMemberRequestDto request) {
        findEntityById(projectId);
        ProjectMembership membership = projectMembershipRepository
                .findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new MemberNotFoundException("Membership not found for project " + projectId + " and user " + userId));

        membership.getRoles().clear();
        membership.getRoles().addAll(request.getRoles());
        projectMembershipRepository.save(membership);
    }

    @Override
    public void removeMemberFromProject(Long projectId, Long userId) {
        findEntityById(projectId);
        ProjectMembership membership = projectMembershipRepository
                .findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new MemberNotFoundException("Membership not found for project " + projectId + " and user " + userId));

        projectMembershipRepository.delete(membership);
    }

    @Override
    public void deleteProject(Long id) {
        Project project = findEntityById(id);
        projectRepository.delete(project);
    }

    @Override
    public ProjectResponseDto updateProject(Long id, ProjectRequestDTO dto) {
        Project project = findEntityById(id);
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
        return PageResponseDTO.from(page, mapper::toResponseDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectDetailsDto getProject(Long id) {
        return mapper.toProjectDetailsDto(findEntityById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Project findEntityById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found with id: " + id));
    }
}
