package org.example.scrumproject.service;

import org.example.scrumproject.dto.backlog.ProductBacklogDetailsDto;
import org.example.scrumproject.dto.backlog.ProductBacklogResponseDto;
import org.example.scrumproject.entity.ProductBacklog;
import org.example.scrumproject.entity.Project;
import org.example.scrumproject.exception.ProductBacklogNotFoundException;
import org.example.scrumproject.mapper.ProductBacklogMapper;
import org.example.scrumproject.repository.ProductBacklogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;
import java.util.Optional;

class ProductBacklogServiceImplTest {

    @Mock
    private ProductBacklogRepository productBacklogRepository;

    @Mock
    private ProductBacklogMapper mapper;


    @InjectMocks
    private ProductBacklogServiceImpl productBacklogService;

    private Project project;
    private ProductBacklog productBacklog;
    private ProductBacklogResponseDto responseDto;
    private ProductBacklogDetailsDto detailsDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        project = Project.builder().id(1L).name("Test Project").build();
        productBacklog = new ProductBacklog();
        productBacklog.setId(1L);
        productBacklog.setProject(project);

        responseDto = ProductBacklogResponseDto.builder()
                .id(1L)
                .projectId(1L)
                .userStoriesCount(0)
                .build();

        detailsDto = ProductBacklogDetailsDto.builder()
                .id(1L)
                .projectId(1L)
                .userStories(List.of())
                .build();
    }

    @Test
    void testGetProductBacklog() {
        when(productBacklogRepository.findByProjectId(1L)).thenReturn(Optional.of(productBacklog));
        when(mapper.toResponseDto(productBacklog)).thenReturn(responseDto);

        ProductBacklogResponseDto result = productBacklogService.getProductBacklog(1L);

        assertThat(result).isNotNull();
        assertThat(result.getProjectId()).isEqualTo(1L);
        verify(productBacklogRepository).findByProjectId(1L);
    }

    @Test
    void testGetProductBacklog_NotFound() {
        when(productBacklogRepository.findByProjectId(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productBacklogService.getProductBacklog(1L))
                .isInstanceOf(ProductBacklogNotFoundException.class);
    }

    @Test
    void testGetProductBacklogDetails() {
        when(productBacklogRepository.findByProjectId(1L)).thenReturn(Optional.of(productBacklog));
        when(mapper.toDetailsDto(productBacklog)).thenReturn(detailsDto);

        ProductBacklogDetailsDto result = productBacklogService.getProductBacklogDetails(1L);

        assertThat(result).isNotNull();
        assertThat(result.getProjectId()).isEqualTo(1L);
        verify(productBacklogRepository).findByProjectId(1L);
    }
}
