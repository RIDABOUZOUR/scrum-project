package org.example.scrumproject.service;

import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.userstory.UserStoryRequestDto;
import org.example.scrumproject.dto.userstory.UserStoryResponseDto;
import org.example.scrumproject.entity.UserStory;
import org.springframework.data.domain.Pageable;
import org.example.scrumproject.enums.Status;

public interface UserStoryService {
    UserStoryResponseDto createUserStory(Long projectId, UserStoryRequestDto dto);
    UserStoryResponseDto getUserStory(Long projectId, Long id);
    void deleteUserStory(Long projectId, Long id);
    UserStoryResponseDto updateUserStory(Long projectId, Long id, UserStoryRequestDto dto);
    UserStoryResponseDto updateStatus(Long projectId, Long id, Status status);
    PageResponseDTO<UserStoryResponseDto> getAllUserStoriesByProject(Long projectId, Pageable pageable);

    /** Returns the story only if it belongs to the given project, otherwise throws {@code UserStoryNotFoundException}. */
    UserStory findEntityInProject(Long projectId, Long id);
}
