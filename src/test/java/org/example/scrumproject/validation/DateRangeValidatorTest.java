package org.example.scrumproject.validation;

import org.example.scrumproject.dto.project.ProjectRequestDTO;
import org.example.scrumproject.dto.sprint.SprintRequestDto;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class DateRangeValidatorTest {

    private final DateRangeValidator validator = new DateRangeValidator();

    @Test
    void startAfterEnd_isInvalid() {
        SprintRequestDto dto = SprintRequestDto.builder()
                .startDate(LocalDate.of(2026, 5, 10)).endDate(LocalDate.of(2026, 5, 1)).build();
        assertThat(validator.isValid(dto, null)).isFalse();
    }

    @Test
    void sameDayOrOrdered_isValid() {
        LocalDate day = LocalDate.of(2026, 5, 10);
        assertThat(validator.isValid(ProjectRequestDTO.builder().startDate(day).endDate(day).build(), null)).isTrue();
        assertThat(validator.isValid(ProjectRequestDTO.builder().startDate(day).endDate(day.plusDays(1)).build(), null)).isTrue();
    }

    @Test
    void missingDates_areLeftToNotNull() {
        assertThat(validator.isValid(SprintRequestDto.builder().build(), null)).isTrue();
    }
}
