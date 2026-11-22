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
import org.example.scrumproject.exception.BusinessRuleException;
import org.example.scrumproject.security.ProjectSecurity;
import org.springframework.security.access.AccessDeniedException;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMapper mapper;
    private final ProductBacklogService productBacklogService;
    private final UserRepository userRepository;
    private final ProjectMembershipRepository projectMembershipRepository;
    private final ProjectSecurity projectSecurity;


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

        if (request.getRoles().contains(Role.PRODUCT_OWNER)) {
            requireProductOwner(projectId, "Only a Product Owner can grant the Product Owner role");
        }

        membership.getRoles().addAll(request.getRoles());
        projectMembershipRepository.save(membership);
    }

    @Override
    public void updateMemberRoles(Long projectId, Long userId, UpdateMemberRequestDto request) {
        findEntityById(projectId);
        ProjectMembership membership = findMembership(projectId, userId);

        boolean wasOwner = isOwner(membership);
        boolean staysOwner = request.getRoles().contains(Role.PRODUCT_OWNER);
        if (wasOwner || staysOwner) {
            // Granting, keeping or revoking PRODUCT_OWNER: a Scrum Master must not promote himself
            // (he could then delete the project) nor demote the Product Owner.
            requireProductOwner(projectId, "Only a Product Owner can change the roles of a Product Owner "
                    + "or grant the Product Owner role");
        }
        if (wasOwner && !staysOwner) {
            requireAnotherOwner(projectId, "The project must keep at least one Product Owner");
        }

        membership.getRoles().clear();
        membership.getRoles().addAll(request.getRoles());
        projectMembershipRepository.save(membership);
    }

    @Override
    public void removeMemberFromProject(Long projectId, Long userId) {
        findEntityById(projectId);
        ProjectMembership membership = findMembership(projectId, userId);

        if (isOwner(membership)) {
            requireProductOwner(projectId, "Only a Product Owner can remove a Product Owner");
            requireAnotherOwner(projectId, "The last Product Owner cannot be removed from the project");
        }

        projectMembershipRepository.delete(membership);
    }

    private ProjectMembership findMembership(Long projectId, Long userId) {
        return projectMembershipRepository
                .findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new MemberNotFoundException("Membership not found for project " + projectId + " and user " + userId));
    }

    private static boolean isOwner(ProjectMembership membership) {
        return membership.getRoles() != null && membership.getRoles().contains(Role.PRODUCT_OWNER);
    }

    /** The caller must be a PRODUCT_OWNER of the project (or a system admin). */
    private void requireProductOwner(Long projectId, String message) {
        if (!projectSecurity.hasAnyRole(projectId, Role.PRODUCT_OWNER.name())) {
            throw new AccessDeniedException(message);
        }
    }

    /** Called before removing the PRODUCT_OWNER role from one member: another owner must remain. */
    private void requireAnotherOwner(Long projectId, String message) {
        if (projectMembershipRepository.countByProjectIdAndRole(projectId, Role.PRODUCT_OWNER) <= 1) {
            throw new BusinessRuleException(message);
        }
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
