package com.smartqueue.dto;

public record StaffResponse(Long id, Long userId, String fullName, String email, String phone, String employeeCode,
                            Long branchId, String branchName, Long counterId, String counterName, boolean active) {
}
