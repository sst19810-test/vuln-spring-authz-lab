package com.acme.sastlab.dto;

public record DocumentUpdateRequest(
    Long ownerId,
    Long actingUserId,
    String title,
    String body
) {
}
