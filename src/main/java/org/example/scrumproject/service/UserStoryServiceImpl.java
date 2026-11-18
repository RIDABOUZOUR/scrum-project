package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.userstory.UserStoryRequestDto;
import org.example.scrumproject.dto.userstory.UserStoryResponseDto;
import org.example.scrumproject.entity.Epic;
import org.example.scrumproject.entity.ProductBacklog;
import org.example.scrumproject.entity.UserStory;
import org.example.scrumproject.enums.Status;
import org.example.scrumproject.exception.UserStoryNotFoundException;
import org.example.scrumproject.mapper.UserStoryMapper;
import org.example.scrumproject.repository.UserStoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserStoryServiceImpl implements UserStoryService {

    private final UserStoryRepository userStoryRepository;
    private final ProductBacklogService productBacklogService;
    private final EpicService epicService;
    private final UserStoryMapper userStoryMapper;

    @Override
    public UserStoryResponseDto createUserStory(Long projectId, UserStoryRequestDto dto) {
        ProductBacklog backlog = productBacklogService.findEntityByProjectId(projectId);

        UserStory userStory = userStoryMapper.toEntity(dto);
        userStory.setProductBacklog(backlog);
        userStory.setStatus(Status.TODO);

        if (dto.getEpicId() != null) {
            // The epic must belong to the same project as the story
            Epic epic = epicService.findEntityInProject(projectId, dto.getEpicId());
            userStory.setEpic(epic);
        }

        return userStoryMapper.toResponseDto(userStoryRepository.save(userStory));
    }

    @Override
    @Transactional(readOnly = true)
    public UserStoryResponseDto getUserStory(Long projectId, Long id) {
        return userStoryMapper.toResponseDto(findEntityInProject(projectId, id));
    }

    @Override
    public void deleteUserStory(Long projectId, Long id) {
        UserStory userStory = findEntityInProject(projectId, id);
        userStoryRepository.delete(userStory);
    }

    @Override
    public UserStoryResponseDto updateUserStory(Long projectId, Long id, UserStoryRequestDto dto) {
        UserStory userStory = findEntityInProject(projectId, id);

        userStoryMapper.updateUserStoryFromDto(dto, userStory);

        if (dto.getStatus() != null) {
            userStory.setStatus(dto.getStatus());
        }

        if (dto.getEpicId() != null) {
            Epic epic = epicService.findEntityInProject(projectId, dto.getEpicId());
            userStory.setEpic(epic);
        } else {
            userStory.setEpic(null);
        }

        return userStoryMapper.toResponseDto(userStoryRepository.save(userStory));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<UserStoryResponseDto> getAllUserStoriesByProject(Long projectId, Pageable pageable) {
        Page<UserStory> page = userStoryRepository.findAllByProductBacklogProjectId(projectId, pageable);
        PageResponseDTO<UserStoryResponseDto> response = new PageResponseDTO<>();
        response.setContent(page.getContent().stream()
                .map(userStoryMapper::toResponseDto)
                .toList());
        response.setPage(page.getNumber());
        response.setSize(page.getSize());
        response.setTotalElements(page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public UserStory findEntityInProject(Long projectId, Long id) {
        return userStoryRepository.findByIdAndProductBacklogProjectId(id, projectId)
                .orElseThrow(() -> new UserStoryNotFoundException(
                        "User Story not found with id: " + id + " in project " + projectId));
    }
}
