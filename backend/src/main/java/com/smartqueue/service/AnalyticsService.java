package com.smartqueue.service;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartqueue.dto.AnalyticsResponse;
import com.smartqueue.dto.AnalyticsResponse.CounterStat;
import com.smartqueue.dto.AnalyticsResponse.DayStat;
import com.smartqueue.dto.AnalyticsResponse.HourStat;
import com.smartqueue.dto.AnalyticsResponse.ServiceCount;
import com.smartqueue.dto.AnalyticsResponse.StatusCount;
import com.smartqueue.entity.Role;
import com.smartqueue.entity.Token;
import com.smartqueue.entity.TokenStatus;
import com.smartqueue.repository.CounterRepository;
import com.smartqueue.repository.StaffRepository;
import com.smartqueue.repository.TokenRepository;
import com.smartqueue.repository.UserRepository;

@Service
public class AnalyticsService {

    private final TokenRepository tokenRepository;
    private final CounterRepository counterRepository;
    private final StaffRepository staffRepository;
    private final UserRepository userRepository;

    public AnalyticsService(TokenRepository tokenRepository, CounterRepository counterRepository,
                            StaffRepository staffRepository, UserRepository userRepository) {
        this.tokenRepository = tokenRepository;
        this.counterRepository = counterRepository;
        this.staffRepository = staffRepository;
        this.userRepository = userRepository;
    }

    /** Daily statistics plus a trend over the last {@code days} days (1-90). */
    @Transactional(readOnly = true)
    public AnalyticsResponse analytics(int days) {
        int range = Math.max(1, Math.min(days, 90));
        LocalDate today = LocalDate.now();
        LocalDate from = today.minusDays(range - 1L);
        List<Token> all = tokenRepository.findByBusinessDateBetweenOrderByIdAsc(from, today);
        List<Token> todays = all.stream().filter(t -> t.getBusinessDate().equals(today)).toList();

        Map<TokenStatus, Long> statusCounts = new EnumMap<>(TokenStatus.class);
        for (TokenStatus s : TokenStatus.values()) {
            statusCounts.put(s, 0L);
        }
        todays.forEach(t -> statusCounts.merge(t.getStatus(), 1L, Long::sum));

        double avgWait = todays.stream().filter(t -> t.getCalledAt() != null)
                .mapToLong(t -> Duration.between(t.getCreatedAt(), t.getCalledAt()).toSeconds()).average().orElse(0) / 60.0;
        double avgService = todays.stream().filter(t -> t.getStartedAt() != null && t.getCompletedAt() != null
                        && t.getStatus() == TokenStatus.COMPLETED)
                .mapToLong(t -> Duration.between(t.getStartedAt(), t.getCompletedAt()).toSeconds()).average().orElse(0) / 60.0;

        List<ServiceCount> byService = todays.stream()
                .collect(Collectors.groupingBy(t -> t.getService().getName(), TreeMap::new, Collectors.counting()))
                .entrySet().stream().map(e -> new ServiceCount(e.getKey(), e.getValue())).toList();

        List<StatusCount> byStatus = statusCounts.entrySet().stream()
                .map(e -> new StatusCount(e.getKey().name(), e.getValue())).toList();

        List<DayStat> trend = new ArrayList<>();
        for (int i = 0; i < range; i++) {
            LocalDate day = from.plusDays(i);
            List<Token> ofDay = all.stream().filter(t -> t.getBusinessDate().equals(day)).toList();
            trend.add(new DayStat(day, ofDay.size(),
                    ofDay.stream().filter(t -> t.getStatus() == TokenStatus.COMPLETED).count(),
                    ofDay.stream().filter(t -> t.getStatus() == TokenStatus.CANCELLED).count()));
        }

        long[] perHour = new long[24];
        todays.forEach(t -> perHour[t.getCreatedAt().getHour()]++);
        List<HourStat> hourly = new ArrayList<>();
        for (int h = 0; h < 24; h++) {
            hourly.add(new HourStat(h, perHour[h]));
        }

        List<CounterStat> counters = all.stream()
                .filter(t -> t.getStatus() == TokenStatus.COMPLETED && t.getCounter() != null)
                .collect(Collectors.groupingBy(t -> t.getCounter().getBranch().getName() + " / " + t.getCounter().getName(),
                        TreeMap::new, Collectors.counting()))
                .entrySet().stream().map(e -> new CounterStat(e.getKey(), e.getValue())).toList();

        long waiting = statusCounts.get(TokenStatus.WAITING);
        long inProgress = statusCounts.get(TokenStatus.CALLED) + statusCounts.get(TokenStatus.SERVING);
        return new AnalyticsResponse(todays.size(), waiting, inProgress, statusCounts.get(TokenStatus.COMPLETED),
                statusCounts.get(TokenStatus.CANCELLED), statusCounts.get(TokenStatus.SKIPPED),
                Math.round(avgWait * 10) / 10.0, Math.round(avgService * 10) / 10.0,
                counterRepository.countByActiveTrue(), staffRepository.countByCounterIsNotNull(),
                userRepository.countByRole(Role.CUSTOMER), byService, byStatus, trend, hourly, counters);
    }
}
