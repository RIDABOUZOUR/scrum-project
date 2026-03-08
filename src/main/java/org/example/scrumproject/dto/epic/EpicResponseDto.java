package org.example.scrumproject.dto.epic;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EpicResponseDto {
    private Long id;
    private String title;
    private Long productBacklogId;
}
