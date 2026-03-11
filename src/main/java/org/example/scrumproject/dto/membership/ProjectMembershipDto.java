package org.example.scrumproject.dto.membership;

import lombok.*;
import org.example.scrumproject.enums.Role;

import java.util.Set;

@Getter @Setter @Builder @AllArgsConstructor @NoArgsConstructor
public class ProjectMembershipDto {
    private Long id;
    private Long userId;
    private String username;
    private Set<Role> roles;
}
