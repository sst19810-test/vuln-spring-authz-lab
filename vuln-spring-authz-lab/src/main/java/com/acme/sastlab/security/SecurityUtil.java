package com.acme.sastlab.security;

import org.springframework.security.core.Authentication;

public final class SecurityUtil {
    private SecurityUtil() {
    }

    /**
     * Small helper for the safe examples. In a real app, this mapping would come from a user table
     * or custom UserDetails implementation.
     */
    public static Long currentUserId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("No authenticated user");
        }
        return switch (authentication.getName()) {
            case "alice" -> 1L;
            case "bob" -> 2L;
            case "admin" -> 99L;
            default -> throw new IllegalArgumentException("Unknown test principal: " + authentication.getName());
        };
    }
}
