package org.example.scrumproject.dto.backlog;

import lombok.*;
import org.example.scrumproject.dto.userstory.UserStoryResponseDto;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductBacklogDetailsDto {
    private Long id;
    private Long projectId;
    private List<UserStoryResponseDto> userStories;
}
