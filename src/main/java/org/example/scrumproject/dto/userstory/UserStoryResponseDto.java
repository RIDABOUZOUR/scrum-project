package org.example.scrumproject.dto.userstory;

import lombok.*;
import org.example.scrumproject.enums.Priority;
import org.example.scrumproject.enums.Status;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserStoryResponseDto {
    private Long id;
    private String description;
    private Priority priority;
    private Status status;
    private Long productBacklogId;
    private Long epicId;
}
