package com.smartqueue.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smartqueue.dto.AnalyticsResponse;
import com.smartqueue.dto.QueueSnapshot;
import com.smartqueue.dto.TokenResponse;
import com.smartqueue.entity.TokenStatus;
import com.smartqueue.service.AnalyticsService;
import com.smartqueue.service.QueueService;
import com.smartqueue.service.TokenService;

/** Monitoring, token reports and analytics for the admin / branch manager. */
@RestController
@RequestMapping("/api/admin")
public class AdminReportController {

    private final TokenService tokenService;
    private final QueueService queueService;
    private final AnalyticsService analyticsService;

    public AdminReportController(TokenService tokenService, QueueService queueService, AnalyticsService analyticsService) {
        this.tokenService = tokenService;
        this.queueService = queueService;
        this.analyticsService = analyticsService;
    }

    @GetMapping("/tokens")
    public List<TokenResponse> tokens(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) TokenStatus status,
            @RequestParam(required = false) Long serviceId) {
        return tokenService.adminList(date, status, serviceId);
    }

    @GetMapping("/queues")
    public List<QueueSnapshot> queues() {
        return queueService.allSnapshots();
    }

    @GetMapping("/analytics")
    public AnalyticsResponse analytics(@RequestParam(defaultValue = "7") int days) {
        return analyticsService.analytics(days);
    }
}
