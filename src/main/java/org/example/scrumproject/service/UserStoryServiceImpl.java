package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.userstory.UserStoryRequestDto;
import org.example.scrumproject.dto.userstory.UserStoryResponseDto;
import org.example.scrumproject.entity.Epic;
import org.example.scrumproject.entity.ProductBacklog;
import org.example.scrumproject.entity.UserStory;
import org.example.scrumproject.enums.Status;
import org.example.scrumproject.exception.EpicNotFoundException;
import org.example.scrumproject.exception.ProductBacklogNotFoundException;
import org.example.scrumproject.exception.UserStoryNotFoundException;
import org.example.scrumproject.mapper.UserStoryMapper;
import org.example.scrumproject.repository.EpicRepository;
import org.example.scrumproject.repository.ProductBacklogRepository;
import org.example.scrumproject.repository.UserStoryRepository;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserStoryServiceImpl implements UserStoryService {

    private final UserStoryRepository userStoryRepository;
    private final ProductBacklogRepository productBacklogRepository;
    private final EpicRepository epicRepository;
    private final UserStoryMapper userStoryMapper;

    @Override
    public UserStoryResponseDto createUserStory(Long projectId, UserStoryRequestDto dto) {
        ProductBacklog backlog = productBacklogRepository.findByProjectId(projectId)
                .orElseThrow(() -> new ProductBacklogNotFoundException("Product Backlog not found for project id: " + projectId));
        
        UserStory userStory = userStoryMapper.toEntity(dto);
        userStory.setProductBacklog(backlog);
        userStory.setStatus(Status.TODO);
        
        if (dto.getEpicId() != null) {
            Epic epic = epicRepository.findById(dto.getEpicId())
                    .orElseThrow(() -> new EpicNotFoundException("Epic not found with id: " + dto.getEpicId()));
            userStory.setEpic(epic);
        }
        
        return userStoryMapper.toResponseDto(userStoryRepository.save(userStory));
    }

    @Override
    public UserStoryResponseDto getUserStory(Long id) {
        UserStory userStory = userStoryRepository.findById(id)
                .orElseThrow(() -> new UserStoryNotFoundException("User Story not found with id: " + id));
        return userStoryMapper.toResponseDto(userStory);
    }

    @Override
    public void deleteUserStory(Long id) {
        if (!userStoryRepository.existsById(id)) {
            throw new UserStoryNotFoundException("User Story not found with id: " + id);
        }
        userStoryRepository.deleteById(id);
    }

    @Override
    public UserStoryResponseDto updateUserStory(Long id, UserStoryRequestDto dto) {
        UserStory userStory = userStoryRepository.findById(id)
                .orElseThrow(() -> new UserStoryNotFoundException("User Story not found with id: " + id));
        
        userStoryMapper.updateUserStoryFromDto(dto, userStory);
        
        if (dto.getEpicId() != null) {
            Epic epic = epicRepository.findById(dto.getEpicId())
                    .orElseThrow(() -> new EpicNotFoundException("Epic not found with id: " + dto.getEpicId()));
            userStory.setEpic(epic);
        } else {
            userStory.setEpic(null);
        }
        
        return userStoryMapper.toResponseDto(userStoryRepository.save(userStory));
    }

    @Override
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
}
