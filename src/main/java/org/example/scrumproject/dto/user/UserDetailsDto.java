package org.example.scrumproject.dto.user;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserDetailsDto {
    private Long id;
    private String username;
    private String email;
    private int totalProjects;
    private int totalTasks;
    private java.util.List<org.example.scrumproject.dto.membership.ProjectMembershipResponseDto> memberships;
}
