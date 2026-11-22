package org.example.scrumproject.mapper;

import org.example.scrumproject.dto.userstory.UserStoryRequestDto;
import org.example.scrumproject.dto.userstory.UserStoryResponseDto;
import org.example.scrumproject.entity.UserStory;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface UserStoryMapper {

    @Mapping(target = "epic", ignore = true)
    @Mapping(target = "status", ignore = true)
    UserStory toEntity(UserStoryRequestDto dto);

    @Mapping(target = "productBacklogId", source = "productBacklog.id")
    @Mapping(target = "epicId", source = "epic.id")
    UserStoryResponseDto toResponseDto(UserStory userStory);

    /**
     * Fields absent from the request (null), e.g. priority, keep their current value.
     * The status is not mapped here: the service only changes it when the request carries one.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "epic", ignore = true)
    @Mapping(target = "status", ignore = true)
    void updateUserStoryFromDto(UserStoryRequestDto dto, @MappingTarget UserStory userStory);

    @Mapping(target = "epicId", source = "epic.id")
    UserStoryRequestDto toRequestDto(UserStory userStory);
}
