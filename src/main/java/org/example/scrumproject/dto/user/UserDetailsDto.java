package org.example.scrumproject.dto.user;

import lombok.*;
import org.example.scrumproject.enums.Role;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserDetailsDto {
    private Long id;
    private String username;
    private String email;
    private Role role;
    private int totalProjects;
    private int totalTasks;
}
