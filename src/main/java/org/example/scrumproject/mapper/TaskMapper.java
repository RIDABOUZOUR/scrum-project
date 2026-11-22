package org.example.scrumproject.mapper;

import org.example.scrumproject.dto.task.TaskRequestDto;
import org.example.scrumproject.dto.task.TaskResponseDto;
import org.example.scrumproject.entity.Task;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface TaskMapper {

    @Mapping(target = "userStoryId", source = "userStory.id")
    @Mapping(target = "assignedUserId", source = "assignedUser.id")
    @Mapping(target = "userStoryDescription", source = "userStory.description")
    @Mapping(target = "projectId", source = "userStory.productBacklog.project.id")
    @Mapping(target = "projectName", source = "userStory.productBacklog.project.name")
    TaskResponseDto toResponseDto(Task task);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userStory", ignore = true)
    @Mapping(target = "assignedUser", ignore = true)
    Task toEntity(TaskRequestDto dto);

    /** Fields absent from the request (null), e.g. status, keep their current value. */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userStory", ignore = true)
    @Mapping(target = "assignedUser", ignore = true)
    void updateTaskFromDto(TaskRequestDto dto, @MappingTarget Task task);
}
