package com.smartqueue.dto;

/**
 * Published inside a database transaction and handled after commit, so WebSocket clients
 * never see data that was rolled back.
 */
public record QueueEvent(String type, Long branchId, Long serviceId, Long tokenId, String tokenNumber,
                         Long customerUserId, String message) {
}
