package com.smartqueue.entity;

public enum TokenStatus {
    WAITING, CALLED, SERVING, COMPLETED, CANCELLED, SKIPPED;

    public boolean isActive() {
        return this == WAITING || this == CALLED || this == SERVING;
    }
}
