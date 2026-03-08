package org.example.scrumproject.dto.epic;

import lombok.*;
import org.example.scrumproject.dto.userstory.UserStoryResponseDto;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EpicDetailsDto {
    private Long id;
    private String title;
    private Long productBacklogId;
    private List<UserStoryResponseDto> userStories;
}
