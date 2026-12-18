package com.smartqueue.dto;

import java.time.LocalDateTime;

import com.smartqueue.entity.NotificationType;

public record NotificationResponse(Long id, NotificationType type, String message, Long tokenId, String tokenNumber,
                                   boolean read, LocalDateTime createdAt) {
}
