package org.example.scrumproject.service;

import org.example.scrumproject.dto.userstory.UserStoryRequestDto;
import org.example.scrumproject.dto.userstory.UserStoryResponseDto;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.springframework.data.domain.Pageable;

public interface UserStoryService {
    UserStoryResponseDto createUserStory(Long projectId, UserStoryRequestDto dto);
    UserStoryResponseDto getUserStory(Long id);
    void deleteUserStory(Long id);
    UserStoryResponseDto updateUserStory(Long id, UserStoryRequestDto dto);
    PageResponseDTO<UserStoryResponseDto> getAllUserStoriesByProject(Long projectId, Pageable pageable);
    org.example.scrumproject.entity.UserStory findEntityById(Long id);
}
