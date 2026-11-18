package org.example.scrumproject.dto.task;

import lombok.*;
import org.example.scrumproject.enums.Status;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskResponseDto {
    private Long id;
    private String description;
    private Status status;
    private Long userStoryId;
    private Long assignedUserId;
    private String userStoryDescription;
    private Long projectId;
    private String projectName;
}
