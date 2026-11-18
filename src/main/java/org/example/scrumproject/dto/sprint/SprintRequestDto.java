package org.example.scrumproject.dto.sprint;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.scrumproject.validation.DateRange;
import org.example.scrumproject.validation.OnCreate;
import org.example.scrumproject.validation.ValidDateRange;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ValidDateRange
public class SprintRequestDto implements DateRange {
    @NotBlank(message = "Goal is required")
    private String goal;

    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Start date must be today or in the future", groups = OnCreate.class)
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    @Future(message = "End date must be in the future", groups = OnCreate.class)
    private LocalDate endDate;

    // No status field: status only changes through POST .../start and .../complete
}
