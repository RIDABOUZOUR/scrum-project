package org.example.scrumproject.mapper;

import org.example.scrumproject.dto.project.ProjectDetailsDto;
import org.example.scrumproject.dto.project.ProjectRequestDTO;
import org.example.scrumproject.dto.project.ProjectResponseDto;
import org.example.scrumproject.entity.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProjectMapper {

    Project toEntity(ProjectRequestDTO projectRequestDTO);

    ProjectResponseDto toResponseDto(Project project);

    void updateProjectFromDto(ProjectRequestDTO dto, @MappingTarget Project entity);

    @Mapping(target = "totalSprints", expression = "java(project.getSprints() != null ? project.getSprints().size() : 0)")
    @Mapping(target = "totalMembers", expression = "java(project.getMembers() != null ? project.getMembers().size() : 0)")
    ProjectDetailsDto toProjectDetailsDto(Project project);

}