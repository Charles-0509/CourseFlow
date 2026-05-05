package com.course.selection.security;

import java.util.List;

public record AuthUser(Long userId, String username, String role, Long profileId, List<String> authorities) {
}
