package org.example.scrumproject.dto.membership;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.scrumproject.enums.Role;

import java.util.Set;

@Getter @Setter @Builder @AllArgsConstructor @NoArgsConstructor
public class AddMemberRequestDto {
    @NotNull(message = "User ID is required")
    private Long userId;

    @NotEmpty(message = "At least one role is required")
    private Set<Role> roles;
}
