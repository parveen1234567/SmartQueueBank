package com.smartqueue.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartqueue.dto.CallNextRequest;
import com.smartqueue.dto.StaffQueueResponse;
import com.smartqueue.dto.TokenResponse;
import com.smartqueue.service.StaffQueueService;

@RestController
@RequestMapping("/api/staff")
public class StaffController {

    private final StaffQueueService staffQueueService;

    public StaffController(StaffQueueService staffQueueService) {
        this.staffQueueService = staffQueueService;
    }

    @GetMapping("/queue")
    public StaffQueueResponse queue(Principal principal) {
        return staffQueueService.getQueue(principal.getName());
    }

    @PostMapping("/call-next")
    public TokenResponse callNext(@RequestBody(required = false) CallNextRequest request, Principal principal) {
        return staffQueueService.callNext(principal.getName(), request);
    }

    @PutMapping("/tokens/{id}/start")
    public TokenResponse start(@PathVariable Long id, Principal principal) {
        return staffQueueService.start(principal.getName(), id);
    }

    @PutMapping("/tokens/{id}/complete")
    public TokenResponse complete(@PathVariable Long id, Principal principal) {
        return staffQueueService.complete(principal.getName(), id);
    }

    @PutMapping("/tokens/{id}/skip")
    public TokenResponse skip(@PathVariable Long id, Principal principal) {
        return staffQueueService.skip(principal.getName(), id);
    }
}
