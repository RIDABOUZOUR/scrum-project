package org.example.scrumproject.dto.backlog;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductBacklogResponseDto {
    private Long id;
    private Long projectId;
    private int userStoriesCount;
}
