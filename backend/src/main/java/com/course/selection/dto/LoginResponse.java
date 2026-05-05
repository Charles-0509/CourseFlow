package com.course.selection.dto;

public record LoginResponse(
        String token,
        Long userId,
        String username,
        String role,
        Long profileId,
        String displayName
) {
}
