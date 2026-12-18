package com.smartqueue.dto;

/** Optional: lets staff at an "all services" counter choose which service queue to call from. */
public record CallNextRequest(Long serviceId) {
}
