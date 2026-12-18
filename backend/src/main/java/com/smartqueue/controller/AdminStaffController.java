package com.smartqueue.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.smartqueue.dto.AssignCounterRequest;
import com.smartqueue.dto.MessageResponse;
import com.smartqueue.dto.StaffRequest;
import com.smartqueue.dto.StaffResponse;
import com.smartqueue.service.StaffService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/staff")
public class AdminStaffController {

    private final StaffService staffService;

    public AdminStaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping
    public List<StaffResponse> list() {
        return staffService.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StaffResponse create(@Valid @RequestBody StaffRequest request) {
        return staffService.create(request);
    }

    @PutMapping("/{id}")
    public StaffResponse update(@PathVariable Long id, @Valid @RequestBody StaffRequest request) {
        return staffService.update(id, request);
    }

    @PutMapping("/{id}/assign-counter")
    public StaffResponse assignCounter(@PathVariable Long id, @RequestBody AssignCounterRequest request) {
        return staffService.assignCounter(id, request.counterId());
    }

    @DeleteMapping("/{id}")
    public MessageResponse deactivate(@PathVariable Long id) {
        return staffService.deactivate(id);
    }
}
