package com.smartqueue.dto;

import java.util.List;

public record StaffQueueResponse(String staffName, String employeeCode, Long branchId, String branchName,
                                 Long counterId, String counterName, Long counterServiceId, String counterServiceName,
                                 TokenResponse current, List<TokenResponse> waiting, int waitingCount,
                                 long servedToday, long skippedToday) {
}
