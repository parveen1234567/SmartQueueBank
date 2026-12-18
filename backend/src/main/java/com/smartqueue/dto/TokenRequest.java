package com.smartqueue.dto;

import jakarta.validation.constraints.NotNull;

public record TokenRequest(
        @NotNull(message = "Branch is required") Long branchId,
        @NotNull(message = "Service is required") Long serviceId) {
}
