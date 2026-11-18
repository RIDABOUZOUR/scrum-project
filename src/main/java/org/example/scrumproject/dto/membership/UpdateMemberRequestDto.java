package org.example.scrumproject.dto.membership;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import org.example.scrumproject.enums.Role;

import java.util.Set;

@Getter @Setter @Builder @AllArgsConstructor @NoArgsConstructor
public class UpdateMemberRequestDto {
    @NotEmpty(message = "At least one role is required")
    private Set<Role> roles;
}
