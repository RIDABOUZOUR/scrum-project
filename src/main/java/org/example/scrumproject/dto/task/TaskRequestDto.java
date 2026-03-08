package org.example.scrumproject.dto.task;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.example.scrumproject.enums.Status;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskRequestDto {

    @NotBlank(message = "Description is required")
    private String description;

    private Status status;

    private Long assignedUserId;
}
