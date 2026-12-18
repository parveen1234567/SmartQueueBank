package com.smartqueue.dto;

import com.smartqueue.entity.Role;

public record UserResponse(Long id, String fullName, String email, String phone, Role role) {
}
