package org.example.scrumproject.dto.sprint;

import lombok.*;
import org.example.scrumproject.dto.userstory.UserStoryResponseDto;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SprintBacklogResponseDto {
    private Long id;
    private List<UserStoryResponseDto> userStories;
}
