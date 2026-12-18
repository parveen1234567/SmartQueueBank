package com.smartqueue.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.smartqueue.entity.TokenStatus;

public record TokenResponse(Long id, String tokenNumber, TokenStatus status, LocalDate businessDate,
                            Long branchId, String branchName, Long serviceId, String serviceName, String serviceCode,
                            Long counterId, String counterName, String customerName,
                            int position, int peopleAhead, int estimatedWaitMinutes, String nowServing,
                            LocalDateTime createdAt, LocalDateTime calledAt, LocalDateTime startedAt,
                            LocalDateTime completedAt) {
}
