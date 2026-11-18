package org.example.scrumproject.service;

import org.example.scrumproject.dto.page.PageResponseDTO;
import org.example.scrumproject.dto.user.UserDetailsDto;
import org.example.scrumproject.dto.user.UserRequestDto;
import org.example.scrumproject.dto.user.UserResponseDto;
import org.springframework.data.domain.Pageable;
import java.util.List;
import org.example.scrumproject.dto.user.UserSummaryDto;
import org.example.scrumproject.entity.User;

public interface UserService {
    UserResponseDto addUser(UserRequestDto userRequestDto);
    void deleteUser(Long id);
    UserResponseDto updateUser(Long id, UserRequestDto dto);
    void changePassword(String username, String currentPassword, String newPassword);
    PageResponseDTO<UserResponseDto> getAllUsers(Pageable pageable);
    List<UserSummaryDto> getDirectory();
    UserDetailsDto getUser(Long id);
    User findEntityById(Long id);
    User findEntityByUsername(String username);
}
