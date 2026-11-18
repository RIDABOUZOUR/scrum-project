package org.example.scrumproject.service;

import org.example.scrumproject.dto.epic.EpicDetailsDto;
import org.example.scrumproject.dto.epic.EpicRequestDto;
import org.example.scrumproject.dto.epic.EpicResponseDto;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.springframework.data.domain.Pageable;

public interface EpicService {
    EpicResponseDto createEpic(Long projectId, EpicRequestDto dto);
    EpicDetailsDto getEpic(Long id);
    void deleteEpic(Long id);
    EpicResponseDto updateEpic(Long id, EpicRequestDto dto);
    PageResponseDTO<EpicResponseDto> getAllEpicsByProject(Long projectId, Pageable pageable);
    org.example.scrumproject.entity.Epic findEntityById(Long id);
}