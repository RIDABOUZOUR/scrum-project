package org.example.scrumproject.service;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.user.UserDetailsDto;
import org.example.scrumproject.dto.user.UserRequestDto;
import org.example.scrumproject.dto.user.UserResponseDto;
import org.example.scrumproject.entity.User;
import org.example.scrumproject.enums.SystemRole;
import org.example.scrumproject.exception.UserNotFoundException;
import org.example.scrumproject.mapper.UserMapper;
import org.example.scrumproject.repository.UserRepository;
import org.example.scrumproject.security.RefreshTokenService;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImp implements UserService {
    private final UserRepository userRepository;
    private final UserMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    @Lazy
    private final UserService self;

    @Override
    public UserResponseDto addUser(UserRequestDto userRequestDto) {
        User user = mapper.toEntity(userRequestDto);
        // Hash password if not already hashed
        if (userRequestDto.getPassword() != null && !userRequestDto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(userRequestDto.getPassword()));
        }
        if (user.getSystemRoles() == null || user.getSystemRoles().isEmpty()) {
            user.setSystemRoles(Set.of(SystemRole.ROLE_USER));
        }
        User saved = userRepository.save(user);
        return mapper.toResponseDto(saved);
    }

    @Override
    public void deleteUser(Long id) {
        User user = self.findEntityById(id);

        // Unassign tasks to prevent foreign key constraint violations
        if (user.getTasks() != null) {
            user.getTasks().forEach(task -> task.setAssignedUser(null));
        }

        userRepository.delete(user);
    }

    @Override
    public UserResponseDto updateUser(Long id, UserRequestDto dto) {
        User user = self.findEntityById(id);
        mapper.updateUserFromDto(dto, user);
        // Re-hash password if updated
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
            refreshTokenService.revokeAllForUser(user.getId());
        }
        User savedUser = userRepository.save(user);
        return mapper.toResponseDto(savedUser);
    }

    @Override
    public void changePassword(String username, String currentPassword, String newPassword) {
        User user = self.findEntityByUsername(username);
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            // 400 rather than 401: a 401 would log the user out on the client
            throw new IllegalArgumentException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        // Log out every other session; the controller hands the current one a fresh refresh token
        refreshTokenService.revokeAllForUser(user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<UserResponseDto> getAllUsers(Pageable pageable) {
        return PageResponseDTO.from(userRepository.findAll(pageable), mapper::toResponseDto);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<org.example.scrumproject.dto.user.UserSummaryDto> getDirectory() {
        return userRepository.findAll(org.springframework.data.domain.Sort.by("username")).stream()
                .map(u -> new org.example.scrumproject.dto.user.UserSummaryDto(u.getId(), u.getUsername()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetailsDto getUser(Long id) {
        return mapper.toUserDetailsDto(self.findEntityById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public User findEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public User findEntityByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + username));
    }
}
