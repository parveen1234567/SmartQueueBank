package com.smartqueue.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartqueue.dto.BranchResponse;
import com.smartqueue.dto.ServiceResponse;
import com.smartqueue.service.BranchService;
import com.smartqueue.service.ServiceCatalogService;

/** Public, read-only lists used by the home page and the token-generation flow. */
@RestController
@RequestMapping("/api")
public class PublicCatalogController {

    private final BranchService branchService;
    private final ServiceCatalogService serviceCatalogService;

    public PublicCatalogController(BranchService branchService, ServiceCatalogService serviceCatalogService) {
        this.branchService = branchService;
        this.serviceCatalogService = serviceCatalogService;
    }

    @GetMapping("/branches")
    public List<BranchResponse> branches() {
        return branchService.listActive();
    }

    @GetMapping("/services")
    public List<ServiceResponse> services() {
        return serviceCatalogService.listActive();
    }
}
