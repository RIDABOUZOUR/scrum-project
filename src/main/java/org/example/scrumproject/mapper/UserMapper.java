package org.example.scrumproject.mapper;

import org.example.scrumproject.dto.user.UserDetailsDto;
import org.example.scrumproject.dto.user.UserRequestDto;
import org.example.scrumproject.dto.user.UserResponseDto;
import org.example.scrumproject.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = ProjectMembershipMapper.class)
public interface UserMapper {

    @Mapping(target = "systemRoles", ignore = true)
    @Mapping(target = "memberships", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    User toEntity(UserRequestDto userRequestDto);

    UserResponseDto toResponseDto(User user);

    @Mapping(target = "password", ignore = true)
    @Mapping(target = "systemRoles", ignore = true)
    @Mapping(target = "id", ignore = true)
    void updateUserFromDto(UserRequestDto dto, @MappingTarget User entity);

    @Mapping(target = "totalProjects", expression = "java(user.getMemberships() != null ? user.getMemberships().size() : 0)")
    @Mapping(target = "totalTasks", expression = "java(user.getTasks() != null ? user.getTasks().size() : 0)")
    UserDetailsDto toUserDetailsDto(User user);
}
