package com.smartqueue.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ServiceRequest(
        @NotBlank(message = "Service name is required") @Size(max = 80) String name,
        @NotBlank(message = "Service code is required")
        @Pattern(regexp = "^[A-Z]{2,4}$", message = "Code must be 2-4 capital letters, for example CD") String code,
        @Size(max = 255) String description,
        @NotNull(message = "Average service time is required")
        @Min(value = 1, message = "Minimum is 1 minute") @Max(value = 120, message = "Maximum is 120 minutes") Integer avgServiceMinutes,
        Boolean active) {
}
