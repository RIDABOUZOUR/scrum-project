package org.example.scrumproject.enums;

/** Sprint lifecycle: PLANNED -> ACTIVE -> COMPLETED. No other transition is allowed. */
public enum SprintStatus {
    PLANNED,
    ACTIVE,
    COMPLETED;

    public boolean canTransitionTo(SprintStatus next) {
        return switch (this) {
            case PLANNED -> next == ACTIVE;
            case ACTIVE -> next == COMPLETED;
            case COMPLETED -> false;
        };
    }
}
