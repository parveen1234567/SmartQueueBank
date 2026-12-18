package com.smartqueue.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartqueue.dto.BranchRequest;
import com.smartqueue.dto.BranchResponse;
import com.smartqueue.entity.BankBranch;
import com.smartqueue.exception.ConflictException;
import com.smartqueue.exception.ResourceNotFoundException;
import com.smartqueue.repository.BankBranchRepository;

@Service
public class BranchService {

    private final BankBranchRepository repository;

    public BranchService(BankBranchRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> listActive() {
        return repository.findByActiveTrueOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> listAll() {
        return repository.findAllByOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public BranchResponse create(BranchRequest request) {
        String code = request.code().trim().toUpperCase();
        if (repository.existsByCode(code)) {
            throw new ConflictException("Branch code already exists");
        }
        BankBranch branch = new BankBranch();
        apply(branch, request, code);
        return toResponse(repository.save(branch));
    }

    @Transactional
    public BranchResponse update(Long id, BranchRequest request) {
        BankBranch branch = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
        String code = request.code().trim().toUpperCase();
        if (!branch.getCode().equals(code) && repository.existsByCode(code)) {
            throw new ConflictException("Branch code already exists");
        }
        apply(branch, request, code);
        return toResponse(repository.save(branch));
    }

    private void apply(BankBranch branch, BranchRequest r, String code) {
        branch.setName(r.name().trim());
        branch.setCode(code);
        branch.setAddress(r.address());
        branch.setCity(r.city());
        branch.setActive(r.active() == null || r.active());
    }

    private BranchResponse toResponse(BankBranch b) {
        return new BranchResponse(b.getId(), b.getName(), b.getCode(), b.getAddress(), b.getCity(), b.isActive());
    }
}
