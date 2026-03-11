package org.example.scrumproject.dto.project;

import lombok.Builder;
import lombok.Data;
import org.example.scrumproject.dto.membership.ProjectMembershipDto;

import java.time.LocalDate;
import java.util.List;

@Data @Builder
public class ProjectDetailsDto {
    private Long id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalSprints;
    private int totalMembers;
    private List<ProjectMembershipDto> memberships;
}
