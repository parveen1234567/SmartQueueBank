package com.smartqueue.dto;

import com.smartqueue.entity.Role;

public record AuthResponse(String token, Long userId, String fullName, String email, Role role) {
}
