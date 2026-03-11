package org.example.scrumproject.dto.project;

import lombok.*;
import org.example.scrumproject.dto.membership.ProjectMembershipDto;

import java.time.LocalDate;
import java.util.List;

@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class ProjectResponseDto {
    private Long id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<ProjectMembershipDto> memberships;
}
