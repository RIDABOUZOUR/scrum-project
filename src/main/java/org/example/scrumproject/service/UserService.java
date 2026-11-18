package org.example.scrumproject.service;

import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.user.UserDetailsDto;
import org.example.scrumproject.dto.user.UserRequestDto;
import org.example.scrumproject.dto.user.UserResponseDto;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserResponseDto addUser(UserRequestDto userRequestDto);
    void deleteUser(Long id);
    UserResponseDto updateUser(Long id, UserRequestDto dto);
    void changePassword(String username, String currentPassword, String newPassword);
    PageResponseDTO<UserResponseDto> getAllUsers(Pageable pageable);
    java.util.List<org.example.scrumproject.dto.user.UserSummaryDto> getDirectory();
    UserDetailsDto getUser(Long id);
    org.example.scrumproject.entity.User findEntityById(Long id);
    org.example.scrumproject.entity.User findEntityByUsername(String username);
}
