package org.example.scrumproject.dto.project;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.*;
import org.example.scrumproject.validation.DateRange;
import org.example.scrumproject.validation.OnCreate;
import org.example.scrumproject.validation.ValidDateRange;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ValidDateRange
public class ProjectRequestDTO implements DateRange {
    @NotBlank(message = "Project name is required")
    @Size(max = 100)
    private String name;

    @NotBlank(message = "Description is required")
    @Size(max = 500)
    private String description;

    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Start date must be today or future", groups = OnCreate.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    @Future(message = "End date must be in the future", groups = OnCreate.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
}
