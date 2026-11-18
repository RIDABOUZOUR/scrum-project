package org.example.scrumproject.service;

import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.project.ProjectDetailsDto;
import org.example.scrumproject.dto.project.ProjectRequestDTO;
import org.example.scrumproject.dto.project.ProjectResponseDto;
import org.example.scrumproject.dto.membership.AddMemberRequestDto;
import org.example.scrumproject.dto.membership.UpdateMemberRequestDto;
import org.example.scrumproject.entity.Project;
import org.springframework.data.domain.Pageable;

public interface ProjectService {
        ProjectResponseDto addProject(ProjectRequestDTO projectRequestDTO, String creatorUsername);
        void deleteProject(Long id);
        ProjectResponseDto updateProject(Long id, ProjectRequestDTO dto);
        PageResponseDTO<ProjectResponseDto> getAllProjects(Pageable pageable);
        PageResponseDTO<ProjectResponseDto> getProjectsForUser(String username, Pageable pageable);
        ProjectDetailsDto getProject(Long id);
        Project findEntityById(Long id);
    void addMemberToProject(Long projectId, AddMemberRequestDto request);
    void updateMemberRoles(Long projectId, Long userId, UpdateMemberRequestDto request);
    void removeMemberFromProject(Long projectId, Long userId);
}
