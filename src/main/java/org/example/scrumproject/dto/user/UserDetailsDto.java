package org.example.scrumproject.dto.user;

import lombok.*;
import java.util.List;
import org.example.scrumproject.dto.membership.ProjectMembershipResponseDto;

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
    private List<ProjectMembershipResponseDto> memberships;
}
