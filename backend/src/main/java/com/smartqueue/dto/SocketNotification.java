package com.smartqueue.dto;

/** Personal real-time message pushed to /topic/customer/{userId}. */
public record SocketNotification(String type, String message, Long tokenId, String tokenNumber) {
}
