package org.example.scrumproject.service;

import org.example.scrumproject.dto.epic.EpicDetailsDto;
import org.example.scrumproject.dto.epic.EpicRequestDto;
import org.example.scrumproject.dto.epic.EpicResponseDto;
import org.example.scrumproject.entity.Epic;
import org.example.scrumproject.entity.ProductBacklog;
import org.example.scrumproject.mapper.EpicMapper;
import org.example.scrumproject.repository.EpicRepository;
import org.example.scrumproject.repository.ProductBacklogRepository;
import org.example.scrumproject.repository.UserStoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EpicServiceImplTest {

    @Mock
    private EpicRepository epicRepository;
    @Mock
    private ProductBacklogRepository productBacklogRepository;
    @Mock
    private UserStoryRepository userStoryRepository;
    @Mock
    private EpicMapper epicMapper;

    @InjectMocks
    private EpicServiceImpl epicService;

    private Long projectId = 1L;
    private Long epicId = 1L;
    private ProductBacklog backlog;
    private Epic epic;
    private EpicRequestDto requestDto;
    private EpicResponseDto responseDto;
    private EpicDetailsDto detailsDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        backlog = new ProductBacklog();
        backlog.setId(1L);

        epic = Epic.builder().id(epicId).title("Test Epic").productBacklog(backlog).build();

        requestDto = EpicRequestDto.builder().title("Test Epic").build();
        responseDto = EpicResponseDto.builder().id(epicId).title("Test Epic").productBacklogId(1L).build();
        detailsDto = EpicDetailsDto.builder().id(epicId).title("Test Epic").productBacklogId(1L).userStories(Collections.emptyList()).build();
    }

    @Test
    void testCreateEpic() {
        when(productBacklogRepository.findByProjectId(projectId)).thenReturn(Optional.of(backlog));
        when(epicMapper.toEntity(requestDto)).thenReturn(epic);
        when(epicRepository.save(any(Epic.class))).thenReturn(epic);
        when(epicMapper.toResponseDto(epic)).thenReturn(responseDto);

        EpicResponseDto result = epicService.createEpic(projectId, requestDto);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Test Epic");
        verify(epicRepository).save(any(Epic.class));
    }

    @Test
    void testGetEpic() {
        when(epicRepository.findById(epicId)).thenReturn(Optional.of(epic));
        when(epicMapper.toDetailsDto(epic)).thenReturn(detailsDto);

        EpicDetailsDto result = epicService.getEpic(epicId);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Test Epic");
    }

    @Test
    void testDeleteEpic() {
        when(epicRepository.findById(epicId)).thenReturn(Optional.of(epic));
        when(userStoryRepository.findAllByEpicId(epicId)).thenReturn(Collections.emptyList());

        epicService.deleteEpic(epicId);

        verify(userStoryRepository).findAllByEpicId(epicId);
        verify(epicRepository).delete(epic);
    }
}
