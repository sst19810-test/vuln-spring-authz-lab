package com.acme.sastlab.dto;

public record RoleGrantRequest(
    Long targetUserId,
    String newRole,
    String requestedByRole
) {
}
