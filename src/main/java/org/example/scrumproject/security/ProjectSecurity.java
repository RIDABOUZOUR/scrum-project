package org.example.scrumproject.security;

import lombok.RequiredArgsConstructor;
import org.example.scrumproject.entity.ProjectMembership;
import org.example.scrumproject.enums.Role;
import org.example.scrumproject.enums.SystemRole;
import org.example.scrumproject.repository.ProjectMembershipRepository;
import org.example.scrumproject.repository.UserRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Optional;

/**
 * Authorization rules used from {@code @PreAuthorize} expressions, e.g.
 * {@code @PreAuthorize("@projectSecurity.isMember(#projectId)")}.
 *
 * System administrators ({@link SystemRole#ROLE_ADMIN}) pass every check.
 */
@Component("projectSecurity")
@RequiredArgsConstructor
public class ProjectSecurity {

    private final ProjectMembershipRepository membershipRepository;
    private final UserRepository userRepository;

    public boolean isAdmin() {
        Authentication auth = currentAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> SystemRole.ROLE_ADMIN.name().equals(a.getAuthority()));
    }

    /** True when the authenticated user is the user with the given id. */
    @Transactional(readOnly = true)
    public boolean isSelf(Long userId) {
        return currentUsername()
                .flatMap(userRepository::findByUsername)
                .map(u -> u.getId().equals(userId))
                .orElse(false);
    }

    /** True when the authenticated user belongs to the project (any role), or is admin. */
    @Transactional(readOnly = true)
    public boolean isMember(Long projectId) {
        return isAdmin() || findMembership(projectId).isPresent();
    }

    /** True when the authenticated user holds at least one of the given project roles, or is admin. */
    @Transactional(readOnly = true)
    public boolean hasAnyRole(Long projectId, String... roles) {
        if (isAdmin()) {
            return true;
        }
        return findMembership(projectId)
                .map(m -> m.getRoles() != null && Arrays.stream(roles)
                        .map(Role::valueOf)
                        .anyMatch(m.getRoles()::contains))
                .orElse(false);
    }

    private Optional<ProjectMembership> findMembership(Long projectId) {
        if (projectId == null) {
            return Optional.empty();
        }
        return currentUsername()
                .flatMap(username -> membershipRepository.findByProjectIdAndUserUsername(projectId, username));
    }

    private Optional<String> currentUsername() {
        Authentication auth = currentAuthentication();
        return auth == null ? Optional.empty() : Optional.ofNullable(auth.getName());
    }

    private Authentication currentAuthentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return auth;
    }
}
