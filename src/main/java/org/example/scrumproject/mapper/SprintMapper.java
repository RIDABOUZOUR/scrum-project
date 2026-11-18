package org.example.scrumproject.mapper;

import org.example.scrumproject.dto.sprint.SprintBacklogResponseDto;
import org.example.scrumproject.dto.sprint.SprintRequestDto;
import org.example.scrumproject.dto.sprint.SprintResponseDto;
import org.example.scrumproject.entity.Sprint;
import org.example.scrumproject.entity.SprintBacklog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {UserStoryMapper.class})
public interface SprintMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sprintBacklog", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "status", ignore = true)
    Sprint toEntity(SprintRequestDto dto);

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "sprintBacklogId", source = "sprintBacklog.id")
    SprintResponseDto toResponseDto(Sprint sprint);

    SprintBacklogResponseDto toBacklogResponseDto(SprintBacklog backlog);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sprintBacklog", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "status", ignore = true)
    void updateSprintFromDto(SprintRequestDto dto, @MappingTarget Sprint sprint);
}
