package org.example.scrumproject.dto.membership;

import lombok.*;
import org.example.scrumproject.enums.Role;

import java.util.Set;

@Getter @Setter @Builder @AllArgsConstructor @NoArgsConstructor
public class ProjectMembershipResponseDto {
    private Long projectId;
    private String projectName;
    private Set<Role> roles;
}
