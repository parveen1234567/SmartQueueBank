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

import com.smartqueue.dto.BranchRequest;
import com.smartqueue.dto.BranchResponse;
import com.smartqueue.dto.CounterRequest;
import com.smartqueue.dto.CounterResponse;
import com.smartqueue.dto.MessageResponse;
import com.smartqueue.dto.ServiceRequest;
import com.smartqueue.dto.ServiceResponse;
import com.smartqueue.service.BranchService;
import com.smartqueue.service.CounterService;
import com.smartqueue.service.ServiceCatalogService;

import jakarta.validation.Valid;

/** Admin CRUD for branches, banking services and counters. */
@RestController
@RequestMapping("/api/admin")
public class AdminCatalogController {

    private final BranchService branchService;
    private final ServiceCatalogService serviceCatalogService;
    private final CounterService counterService;

    public AdminCatalogController(BranchService branchService, ServiceCatalogService serviceCatalogService,
                                  CounterService counterService) {
        this.branchService = branchService;
        this.serviceCatalogService = serviceCatalogService;
        this.counterService = counterService;
    }

    // ---- branches ----
    @GetMapping("/branches")
    public List<BranchResponse> branches() {
        return branchService.listAll();
    }

    @PostMapping("/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public BranchResponse createBranch(@Valid @RequestBody BranchRequest request) {
        return branchService.create(request);
    }

    @PutMapping("/branches/{id}")
    public BranchResponse updateBranch(@PathVariable Long id, @Valid @RequestBody BranchRequest request) {
        return branchService.update(id, request);
    }

    // ---- banking services ----
    @GetMapping("/services")
    public List<ServiceResponse> services() {
        return serviceCatalogService.listAll();
    }

    @PostMapping("/services")
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceResponse createService(@Valid @RequestBody ServiceRequest request) {
        return serviceCatalogService.create(request);
    }

    @PutMapping("/services/{id}")
    public ServiceResponse updateService(@PathVariable Long id, @Valid @RequestBody ServiceRequest request) {
        return serviceCatalogService.update(id, request);
    }

    @DeleteMapping("/services/{id}")
    public MessageResponse deleteService(@PathVariable Long id) {
        return serviceCatalogService.delete(id);
    }

    // ---- counters ----
    @GetMapping("/counters")
    public List<CounterResponse> counters() {
        return counterService.list();
    }

    @PostMapping("/counters")
    @ResponseStatus(HttpStatus.CREATED)
    public CounterResponse createCounter(@Valid @RequestBody CounterRequest request) {
        return counterService.create(request);
    }

    @PutMapping("/counters/{id}")
    public CounterResponse updateCounter(@PathVariable Long id, @Valid @RequestBody CounterRequest request) {
        return counterService.update(id, request);
    }

    @DeleteMapping("/counters/{id}")
    public MessageResponse deleteCounter(@PathVariable Long id) {
        return counterService.delete(id);
    }
}
