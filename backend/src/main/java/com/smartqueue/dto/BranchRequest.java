package com.smartqueue.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BranchRequest(
        @NotBlank(message = "Branch name is required") @Size(max = 100) String name,
        @NotBlank(message = "Branch code is required") @Size(max = 20) String code,
        @Size(max = 255) String address,
        @Size(max = 80) String city,
        Boolean active) {
}
