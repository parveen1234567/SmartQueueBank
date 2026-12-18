package com.smartqueue.dto;

import java.time.LocalDate;
import java.util.List;

public record AnalyticsResponse(
        long totalToday, long waitingNow, long inProgressNow, long completedToday, long cancelledToday,
        long skippedToday, double avgWaitMinutes, double avgServiceMinutes, long activeCounters, long activeStaff,
        long totalCustomers, List<ServiceCount> byService, List<StatusCount> byStatus, List<DayStat> dailyTrend,
        List<HourStat> hourly, List<CounterStat> counterPerformance) {

    public record ServiceCount(String name, long count) {
    }

    public record StatusCount(String status, long count) {
    }

    public record DayStat(LocalDate date, long generated, long completed, long cancelled) {
    }

    public record HourStat(int hour, long count) {
    }

    public record CounterStat(String counterName, long served) {
    }
}
