package org.example.scrumproject.dto.sprint;

import lombok.*;
import org.example.scrumproject.enums.SprintStatus;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SprintResponseDto {
    private Long id;
    private String goal;
    private LocalDate startDate;
    private LocalDate endDate;
    private SprintStatus status;
    private Long projectId;
    private Long sprintBacklogId;
   // private SprintBacklogResponseDto sprintBacklog;
}
