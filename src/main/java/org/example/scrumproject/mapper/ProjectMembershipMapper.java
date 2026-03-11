package org.example.scrumproject.mapper;

import org.example.scrumproject.dto.membership.ProjectMembershipDto;
import org.example.scrumproject.dto.membership.ProjectMembershipResponseDto;
import org.example.scrumproject.entity.ProjectMembership;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProjectMembershipMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    ProjectMembershipDto toDto(ProjectMembership membership);

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "projectName", source = "project.name")
    ProjectMembershipResponseDto toResponseDto(ProjectMembership membership);
}
