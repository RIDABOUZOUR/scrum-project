package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.project.ProjectDetailsDto;
import org.example.scrumproject.dto.project.ProjectRequestDTO;
import org.example.scrumproject.dto.project.ProjectResponseDto;
import org.example.scrumproject.entity.Project;
import org.example.scrumproject.exception.ProjectNotFoundException;
import org.example.scrumproject.mapper.ProjectMapper;
import org.example.scrumproject.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@RequiredArgsConstructor
class ProjectServiceImpTest {
    @Mock
    private ProjectRepository repository;
    @Mock
    private ProjectMapper mapper;
    @Mock
    private ProductBacklogService productBacklogService;
    @Mock
    private ProjectService self;
    @Mock
    private org.example.scrumproject.repository.UserRepository userRepository;
    @Mock
    private org.example.scrumproject.repository.ProjectMembershipRepository projectMembershipRepository;
    @InjectMocks
    private ProjectServiceImp service;

    private ProjectRequestDTO requestDTO;
    private Project project;
    private ProjectResponseDto responseDTO;
    private ProjectDetailsDto detailsDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        requestDTO = ProjectRequestDTO.builder()
                .name("Test Project")
                .description("Description")
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(10))
                .build();

        project = Project.builder()
                .id(1L)
                .name("Test Project")
                .description("Description")
                .startDate(requestDTO.getStartDate())
                .endDate(requestDTO.getEndDate())
                .build();

        responseDTO = ProjectResponseDto.builder()
                .id(1L)
                .name("Test Project")
                .description("Description")
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .build();
        detailsDto = ProjectDetailsDto.builder()
                .id(1L)
                .name("Test Project")
                .description("Description")
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .build();
    }

    @Test
    void testAddProject() {
        org.example.scrumproject.entity.User creator = org.example.scrumproject.entity.User.builder().id(7L).username("alice").build();
        when(userRepository.findByUsername("alice")).thenReturn(java.util.Optional.of(creator));
        when(mapper.toEntity(requestDTO)).thenReturn(project);
        when(repository.save(project)).thenReturn(project);
        when(mapper.toResponseDto(project)).thenReturn(responseDTO);

        ProjectResponseDto result = service.addProject(requestDTO, "alice");

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);

        verify(mapper).toEntity(requestDTO);
        verify(repository).save(project);
        verify(productBacklogService).createProductBacklog(any(Project.class));
        verify(mapper).toResponseDto(project);
        // The creator becomes PRODUCT_OWNER of the new project
        verify(projectMembershipRepository).save(argThat(m ->
                m.getUser() == creator && m.getProject() == project
                        && m.getRoles().contains(org.example.scrumproject.enums.Role.PRODUCT_OWNER)));
    }

    @Test
    void testDeleteProject(){
        when(self.findEntityById(1L)).thenReturn(project);
        service.deleteProject(1L);
        verify(self).findEntityById(1L);
        verify(repository).delete(project);
    }

    @Test
    void testDeleteProject_NotFound() {
        when(self.findEntityById(1L)).thenThrow(new ProjectNotFoundException("Project not found"));
        assertThatThrownBy(() -> service.deleteProject(1L))
                .isInstanceOf(ProjectNotFoundException.class)
                .hasMessageContaining("Project not found");
        verify(self).findEntityById(1L);
        verify(repository, never()).delete(any());
    }

    @Test
    void testUpdateProject() {
        when(self.findEntityById(1L)).thenReturn(project);
        when(repository.save(project)).thenReturn(project);
        when(mapper.toResponseDto(project)).thenReturn(responseDTO);

        ProjectResponseDto result = service.updateProject(1L, requestDTO);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);

        verify(self).findEntityById(1L);
        verify(mapper).updateProjectFromDto(requestDTO, project);
        verify(repository).save(project);
        verify(mapper).toResponseDto(project);
    }

    @Test
    void testUpdateProject_NotFound() {
        when(self.findEntityById(1L)).thenThrow(new ProjectNotFoundException("Project not found"));

        assertThatThrownBy(() -> service.updateProject(1L, requestDTO))
                .isInstanceOf(ProjectNotFoundException.class)
                .hasMessageContaining("Project not found");

        verify(self).findEntityById(1L);
        verify(repository, never()).save(any());
    }

    @Test
    void testGetAllProjects() {

        Pageable pageable = PageRequest.of(0, 10);
        Page<Project> page = new PageImpl<>(List.of(project), pageable, 1);

        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toResponseDto(project)).thenReturn(responseDTO);

        PageResponseDTO<ProjectResponseDto> result = service.getAllProjects(pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);

        verify(repository).findAll(pageable);
        verify(mapper).toResponseDto(project);
    }

    @Test
    void testGetProject() {
        when(self.findEntityById(1L)).thenReturn(project);
        when(mapper.toProjectDetailsDto(project)).thenReturn(detailsDto);

        ProjectDetailsDto result = service.getProject(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Test Project");

        verify(self).findEntityById(1L);
        verify(mapper).toProjectDetailsDto(project);
    }

    @Test
    void testGetProject_NotFound() {
        when(self.findEntityById(1L)).thenThrow(new ProjectNotFoundException("Project not found with id"));

        assertThatThrownBy(() -> service.getProject(1L))
                .isInstanceOf(ProjectNotFoundException.class)
                .hasMessageContaining("Project not found with id");

        verify(self).findEntityById(1L);
        verify(mapper, never()).toProjectDetailsDto(any());
    }
}