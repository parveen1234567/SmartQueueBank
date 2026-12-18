package com.smartqueue.dto;

import java.util.List;

public record QueueSnapshot(Long branchId, String branchName, Long serviceId, String serviceName, String serviceCode,
                            int waitingCount, int avgServiceMinutes, List<Serving> nowServing,
                            List<String> nextTokens) {

    public record Serving(String tokenNumber, String counterName, String status) {
    }
}
