package com.smartqueue.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smartqueue.dto.QueueSnapshot;
import com.smartqueue.service.QueueService;

@RestController
@RequestMapping("/api/queue")
public class QueueController {

    private final QueueService queueService;

    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }

    /** Live state of one service queue at one branch. */
    @GetMapping("/{serviceId}")
    public QueueSnapshot queue(@PathVariable Long serviceId, @RequestParam Long branchId) {
        return queueService.snapshot(branchId, serviceId);
    }

    /** Live state of every service queue at one branch. */
    @GetMapping("/branch/{branchId}")
    public List<QueueSnapshot> branchQueues(@PathVariable Long branchId) {
        return queueService.branchSnapshots(branchId);
    }
}
