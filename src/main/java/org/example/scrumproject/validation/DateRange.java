package org.example.scrumproject.validation;

import java.time.LocalDate;

/** Implemented by request DTOs that carry a start/end date pair checked by {@link ValidDateRange}. */
public interface DateRange {
    LocalDate getStartDate();
    LocalDate getEndDate();
}
