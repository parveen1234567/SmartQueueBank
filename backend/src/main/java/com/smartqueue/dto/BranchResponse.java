package com.smartqueue.dto;

public record BranchResponse(Long id, String name, String code, String address, String city, boolean active) {
}
