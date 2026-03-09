package org.example.scrumproject.dto.epic;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EpicRequestDto {
    @NotBlank(message = "Title is required")
    @jakarta.validation.constraints.Size(max = 255)
    private String title;
}
