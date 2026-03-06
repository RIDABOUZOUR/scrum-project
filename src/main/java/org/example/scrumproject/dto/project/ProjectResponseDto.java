package org.example.scrumproject.dto.project;

import lombok.*;

import java.time.LocalDate;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class ProjectResponseDto {
    private Long id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
}
