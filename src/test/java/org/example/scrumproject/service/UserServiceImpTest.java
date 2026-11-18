package org.example.scrumproject.service;

import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.user.UserDetailsDto;
import org.example.scrumproject.dto.user.UserRequestDto;
import org.example.scrumproject.dto.user.UserResponseDto;
import org.example.scrumproject.entity.User;
import org.example.scrumproject.exception.UserNotFoundException;
import org.example.scrumproject.mapper.UserMapper;
import org.example.scrumproject.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImpTest {

    @Mock
    private UserRepository repository;

    @Mock
    private UserMapper mapper;

    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private org.example.scrumproject.security.RefreshTokenService refreshTokenService;

    @Mock
    private UserService self;

    @InjectMocks
    private UserServiceImp service;

    private UserRequestDto requestDTO;
    private User user;
    private UserResponseDto responseDTO;
    private UserDetailsDto detailsDto;

    @BeforeEach
    void setUp() {
        requestDTO = UserRequestDto.builder()
                .username("testuser")
                .email("testuser@example.com")
                .password("password123")
                .build();

        user = User.builder()
                .id(1L)
                .username("testuser")
                .email("testuser@example.com")
                .password("$2a$10$hashedPassword")
                .build();

        responseDTO = UserResponseDto.builder()
                .id(1L)
                .username("testuser")
                .email("testuser@example.com")
                .build();

        detailsDto = UserDetailsDto.builder()
                .id(1L)
                .username("testuser")
                .email("testuser@example.com")
                .totalProjects(0)
                .totalTasks(0)
                .build();
    }

    @Test
    void testAddUser() {
        when(mapper.toEntity(requestDTO)).thenReturn(user);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$hashedPassword");
        when(repository.save(user)).thenReturn(user);
        when(mapper.toResponseDto(user)).thenReturn(responseDTO);

        UserResponseDto result = service.addUser(requestDTO);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);

        verify(mapper).toEntity(requestDTO);
        verify(passwordEncoder).encode("password123");
        verify(repository).save(user);
        verify(mapper).toResponseDto(user);
    }

    @Test
    void testAddUser_withNullPassword_skipsEncoding() {
        UserRequestDto noPasswordDto = UserRequestDto.builder()
                .username("testuser")
                .email("testuser@example.com")
                .password(null)
                .build();
        when(mapper.toEntity(noPasswordDto)).thenReturn(user);
        when(repository.save(user)).thenReturn(user);
        when(mapper.toResponseDto(user)).thenReturn(responseDTO);

        UserResponseDto result = service.addUser(noPasswordDto);

        assertThat(result).isNotNull();
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void testDeleteUser() {
        when(self.findEntityById(1L)).thenReturn(user);
        service.deleteUser(1L);
        verify(self).findEntityById(1L);
        verify(repository).delete(user);
    }

    @Test
    void testDeleteUser_NotFound() {
        when(self.findEntityById(1L)).thenThrow(new UserNotFoundException("User not found with id: 1"));
        assertThatThrownBy(() -> service.deleteUser(1L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User not found with id: 1");
        verify(self).findEntityById(1L);
        verify(repository, never()).delete(any());
    }

    @Test
    void testUpdateUser() {
        when(self.findEntityById(1L)).thenReturn(user);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$hashedPassword");
        when(repository.save(user)).thenReturn(user);
        when(mapper.toResponseDto(user)).thenReturn(responseDTO);

        UserResponseDto result = service.updateUser(1L, requestDTO);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);

        verify(self).findEntityById(1L);
        verify(mapper).updateUserFromDto(requestDTO, user);
        verify(passwordEncoder).encode("password123");
        verify(repository).save(user);
        verify(mapper).toResponseDto(user);
    }

    @Test
    void testUpdateUser_NotFound() {
        when(self.findEntityById(1L)).thenThrow(new UserNotFoundException("User not found with id: 1"));

        assertThatThrownBy(() -> service.updateUser(1L, requestDTO))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User not found with id: 1");

        verify(self).findEntityById(1L);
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
        when(self.findEntityById(1L)).thenReturn(user);
        when(mapper.toUserDetailsDto(user)).thenReturn(detailsDto);

        UserDetailsDto result = service.getUser(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("testuser");

        verify(self).findEntityById(1L);
        verify(mapper).toUserDetailsDto(user);
    }

    @Test
    void testGetUser_NotFound() {
        when(self.findEntityById(1L)).thenThrow(new UserNotFoundException("User not found with id: 1"));

        assertThatThrownBy(() -> service.getUser(1L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User not found with id: 1");

        verify(self).findEntityById(1L);
        verify(mapper, never()).toUserDetailsDto(any());
    }

    @Test
    void testFindEntityById_NotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findEntityById(99L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void testFindEntityById_Found() {
        when(repository.findById(1L)).thenReturn(Optional.of(user));

        User found = service.findEntityById(1L);

        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(1L);
    }

    @Test
    void changePassword_WithCorrectCurrentPassword_EncodesNewOne() {
        when(self.findEntityByUsername("testuser")).thenReturn(user);
        when(passwordEncoder.matches("old-password", "$2a$10$hashedPassword")).thenReturn(true);
        when(passwordEncoder.encode("new-password")).thenReturn("$2a$10$newHash");

        service.changePassword("testuser", "old-password", "new-password");

        assertThat(user.getPassword()).isEqualTo("$2a$10$newHash");
        verify(repository).save(user);
        verify(refreshTokenService).revokeAllForUser(1L);
    }

    @Test
    void changePassword_WithWrongCurrentPassword_Rejected() {
        when(self.findEntityByUsername("testuser")).thenReturn(user);
        when(passwordEncoder.matches("wrong", "$2a$10$hashedPassword")).thenReturn(false);

        assertThatThrownBy(() -> service.changePassword("testuser", "wrong", "new-password"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Current password is incorrect");
        verify(repository, never()).save(any());
    }
}
