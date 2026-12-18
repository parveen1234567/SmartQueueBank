package com.smartqueue.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CounterRequest(
        @NotNull(message = "Branch is required") Long branchId,
        @NotBlank(message = "Counter name is required") @Size(max = 50) String name,
        Long serviceId,
        Boolean active) {
}
