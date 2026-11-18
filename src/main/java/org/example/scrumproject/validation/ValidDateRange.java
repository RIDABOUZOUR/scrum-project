package org.example.scrumproject.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/** Class-level constraint: {@code startDate} must not be after {@code endDate} (nulls are left to {@code @NotNull}). */
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DateRangeValidator.class)
public @interface ValidDateRange {
    String message() default "Start date cannot be after end date";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
