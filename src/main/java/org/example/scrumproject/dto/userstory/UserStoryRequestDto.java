package org.example.scrumproject.dto.userstory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.example.scrumproject.enums.Priority;
import org.example.scrumproject.enums.Status;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserStoryRequestDto {
    
    @NotBlank(message = "Description is required")
    @Pattern(regexp = "^As a .+ I want .+ So that .+$", 
             message = "Description must follow the format: As a <type of user> I want <some goal or feature> So that <some benefit or reason>")
    private String description;
    
    private Priority priority;
    
    private Status status;
    
    private Long epicId;
}
