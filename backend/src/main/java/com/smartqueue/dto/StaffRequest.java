package com.smartqueue.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** The password is mandatory when creating staff and optional when updating. */
public record StaffRequest(
        @NotBlank(message = "Full name is required") @Size(max = 100) String fullName,
        @NotBlank(message = "Email is required") @Email(message = "Enter a valid email address") @Size(max = 150) String email,
        @Pattern(regexp = "^$|^(?=.*[A-Za-z])(?=.*\\d).{8,64}$",
                message = "Password must be 8-64 characters and contain a letter and a digit") String password,
        @Pattern(regexp = "^([0-9+\\- ]{7,15})?$", message = "Enter a valid phone number") String phone,
        @NotBlank(message = "Employee code is required") @Size(max = 30) String employeeCode,
        @NotNull(message = "Branch is required") Long branchId,
        Long counterId,
        Boolean active) {
}
