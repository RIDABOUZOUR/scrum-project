package org.example.scrumproject.service;

import org.example.scrumproject.dto.epic.EpicDetailsDto;
import org.example.scrumproject.dto.epic.EpicRequestDto;
import org.example.scrumproject.dto.epic.EpicResponseDto;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.entity.Epic;
import org.springframework.data.domain.Pageable;

public interface EpicService {
    EpicResponseDto createEpic(Long projectId, EpicRequestDto dto);
    EpicDetailsDto getEpic(Long projectId, Long id);
    void deleteEpic(Long projectId, Long id);
    EpicResponseDto updateEpic(Long projectId, Long id, EpicRequestDto dto);
    PageResponseDTO<EpicResponseDto> getAllEpicsByProject(Long projectId, Pageable pageable);

    /** Returns the epic only if it belongs to the given project, otherwise throws {@code EpicNotFoundException}. */
    Epic findEntityInProject(Long projectId, Long id);
}
