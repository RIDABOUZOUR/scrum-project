package org.example.scrumproject.dto.userstory;

import jakarta.validation.constraints.NotNull;
import org.example.scrumproject.enums.Status;

/** Body of PATCH .../userstories/{id}/status: changes only the status, leaving every other field untouched. */
public record UserStoryStatusUpdateDto(@NotNull(message = "Status is required") Status status) {
}
