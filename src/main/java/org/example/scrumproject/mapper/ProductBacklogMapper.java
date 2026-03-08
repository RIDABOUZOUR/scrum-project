package org.example.scrumproject.mapper;

import org.example.scrumproject.dto.backlog.ProductBacklogDetailsDto;
import org.example.scrumproject.dto.backlog.ProductBacklogResponseDto;
import org.example.scrumproject.dto.userstory.UserStoryResponseDto;
import org.example.scrumproject.entity.ProductBacklog;
import org.example.scrumproject.entity.UserStory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductBacklogMapper {

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "userStoriesCount", expression = "java(backlog.getUserStories() != null ? backlog.getUserStories().size() : 0)")
    ProductBacklogResponseDto toResponseDto(ProductBacklog backlog);

    @Mapping(target = "projectId", source = "project.id")
    ProductBacklogDetailsDto toDetailsDto(ProductBacklog backlog);

    UserStoryResponseDto toUserStoryResponseDto(UserStory userStory);

    List<UserStoryResponseDto> toUserStoryResponseDtos(List<UserStory> userStories);
}
