package com.smartqueue.dto;

public record CounterResponse(Long id, Long branchId, String branchName, String name, Long serviceId,
                              String serviceName, boolean active, Long staffId, String staffName) {
}
