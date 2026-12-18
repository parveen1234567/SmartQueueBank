package com.smartqueue.dto;

public record ServiceResponse(Long id, String name, String code, String description, int avgServiceMinutes,
                              boolean active) {
}
