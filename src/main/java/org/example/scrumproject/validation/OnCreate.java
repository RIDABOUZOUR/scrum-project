package org.example.scrumproject.validation;

import jakarta.validation.groups.Default;

/**
 * Validation group for constraints that apply only when a resource is created
 * (e.g. required password, dates in the future). Extends {@link Default} so that
 * {@code @Validated(OnCreate.class)} also runs the regular constraints.
 */
public interface OnCreate extends Default {
}
