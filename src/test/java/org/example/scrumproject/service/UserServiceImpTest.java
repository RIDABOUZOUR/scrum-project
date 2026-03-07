package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.user.UserDetailsDto;
import org.example.scrumproject.dto.user.UserRequestDto;
import org.example.scrumproject.dto.user.UserResponseDto;
import org.example.scrumproject.entity.User;
import org.example.scrumproject.enums.Role;
import org.example.scrumproject.exception.UserNotFoundException;
import org.example.scrumproject.mapper.UserMapper;
import org.example.scrumproject.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RequiredArgsConstructor
class UserServiceImpTest {

    @Mock
    private UserRepository repository;

    @Mock
    private UserMapper mapper;

    @InjectMocks
    private UserServiceImp service;

    private UserRequestDto requestDTO;
    private User user;
    private UserResponseDto responseDTO;
    private UserDetailsDto detailsDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        requestDTO = UserRequestDto.builder()
                .username("testuser")
                .email("testuser@example.com")
                .password("password")
                .role(Role.DEVELOPER)
                .build();

        user = User.builder()
                .id(1L)
                .username("testuser")
                .email("testuser@example.com")
                .password("password")
                .role(Role.DEVELOPER)
                .build();

        responseDTO = UserResponseDto.builder()
                .id(1L)
                .username("testuser")
                .email("testuser@example.com")
                .role(Role.DEVELOPER)
                .build();

        detailsDto = UserDetailsDto.builder()
                .id(1L)
                .username("testuser")
                .email("testuser@example.com")
                .role(Role.DEVELOPER)
                .totalProjects(0)
                .totalTasks(0)
                .build();
    }

    @Test
    void testAddUser() {
        when(mapper.toEntity(requestDTO)).thenReturn(user);
        when(repository.save(user)).thenReturn(user);
        when(mapper.toResponseDto(user)).thenReturn(responseDTO);

        UserResponseDto result = service.addUser(requestDTO);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);

        verify(mapper).toEntity(requestDTO);
        verify(repository).save(user);
        verify(mapper).toResponseDto(user);
    }

    @Test
    void testDeleteUser() {
        when(repository.existsById(1L)).thenReturn(true);
        service.deleteUser(1L);
        verify(repository).existsById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void testDeleteUser_NotFound() {
        when(repository.existsById(1L)).thenReturn(false);
        assertThatThrownBy(() -> service.deleteUser(1L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User not found with id: 1");
        verify(repository).existsById(1L);
        verify(repository, never()).deleteById(any());
    }

    @Test
    void testUpdateUser() {
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(repository.save(user)).thenReturn(user);
        when(mapper.toResponseDto(user)).thenReturn(responseDTO);

        UserResponseDto result = service.updateUser(1L, requestDTO);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);

        verify(repository).findById(1L);
        verify(mapper).updateUserFromDto(requestDTO, user);
        verify(repository).save(user);
        verify(mapper).toResponseDto(user);
    }

    @Test
    void testUpdateUser_NotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateUser(1L, requestDTO))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User not found with id: 1");

        verify(repository).findById(1L);
        verify(repository, never()).save(any());
    }

    @Test
    void testGetAllUsers() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<User> page = new PageImpl<>(List.of(user), pageable, 1);

        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.toResponseDto(user)).thenReturn(responseDTO);

        PageResponseDTO<UserResponseDto> result = service.getAllUsers(pageable);

        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);

        verify(repository).findAll(pageable);
        verify(mapper).toResponseDto(user);
    }

    @Test
    void testGetUser() {
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(mapper.toUserDetailsDto(user)).thenReturn(detailsDto);

        UserDetailsDto result = service.getUser(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("testuser");

        verify(repository).findById(1L);
        verify(mapper).toUserDetailsDto(user);
    }

    @Test
    void testGetUser_NotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getUser(1L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User not found with id: 1");

        verify(repository).findById(1L);
        verify(mapper, never()).toUserDetailsDto(any());
    }
}
