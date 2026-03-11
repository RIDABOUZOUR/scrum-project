package org.example.scrumproject.dto.user;

import lombok.*;
import org.example.scrumproject.dto.membership.ProjectMembershipResponseDto;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponseDto {
    private Long id;
    private String username;
    private String email;
    private List<ProjectMembershipResponseDto> memberships;
}
