package org.example.scrumproject.dto.user;

/** Minimal public view of a user (no email, no memberships), safe to expose to any authenticated user. */
public record UserSummaryDto(Long id, String username) {
}
