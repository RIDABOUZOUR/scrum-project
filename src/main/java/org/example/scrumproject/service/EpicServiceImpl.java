package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.epic.EpicDetailsDto;
import org.example.scrumproject.dto.epic.EpicRequestDto;
import org.example.scrumproject.dto.epic.EpicResponseDto;
import org.example.scrumproject.entity.Epic;
import org.example.scrumproject.entity.ProductBacklog;
import org.example.scrumproject.entity.UserStory;
import org.example.scrumproject.exception.EpicNotFoundException;
import org.example.scrumproject.exception.ProductBacklogNotFoundException;
import org.example.scrumproject.mapper.EpicMapper;
import org.example.scrumproject.repository.EpicRepository;
import org.example.scrumproject.repository.ProductBacklogRepository;
import org.example.scrumproject.repository.UserStoryRepository;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EpicServiceImpl implements EpicService {

    private final EpicRepository epicRepository;
    private final ProductBacklogRepository productBacklogRepository;
    private final UserStoryRepository userStoryRepository;
    private final EpicMapper epicMapper;

    @Override
    public EpicResponseDto createEpic(Long projectId, EpicRequestDto dto) {
        ProductBacklog backlog = productBacklogRepository.findByProjectId(projectId)
                .orElseThrow(() -> new ProductBacklogNotFoundException("Product Backlog not found for project id: " + projectId));
        
        Epic epic = epicMapper.toEntity(dto);
        epic.setProductBacklog(backlog);
        
        return epicMapper.toResponseDto(epicRepository.save(epic));
    }

    @Override
    public EpicDetailsDto getEpic(Long id) {
        Epic epic = epicRepository.findById(id)
                .orElseThrow(() -> new EpicNotFoundException("Epic not found with id: " + id));
        return epicMapper.toDetailsDto(epic);
    }

    @Override
    public void deleteEpic(Long id) {
        Epic epic = epicRepository.findById(id)
                .orElseThrow(() -> new EpicNotFoundException("Epic not found with id: " + id));
        
        // Dissociate user stories from this epic before deleting the epic
        List<UserStory> userStories = userStoryRepository.findAllByEpicId(id);
        for (UserStory us : userStories) {
            us.setEpic(null);
        }
        userStoryRepository.saveAll(userStories);
        
        epicRepository.delete(epic);
    }

    @Override
    public PageResponseDTO<EpicResponseDto> getAllEpicsByProject(Long projectId, Pageable pageable) {
        Page<Epic> page = epicRepository.findAllByProductBacklogProjectId(projectId, pageable);
        PageResponseDTO<EpicResponseDto> response = new PageResponseDTO<>();
        response.setContent(page.getContent().stream()
                .map(epicMapper::toResponseDto)
                .toList());
        response.setPage(page.getNumber());
        response.setSize(page.getSize());
        response.setTotalElements(page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        return response;
    }
}
