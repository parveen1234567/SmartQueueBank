package com.smartqueue.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartqueue.dto.CounterRequest;
import com.smartqueue.dto.CounterResponse;
import com.smartqueue.dto.MessageResponse;
import com.smartqueue.entity.BankBranch;
import com.smartqueue.entity.BankService;
import com.smartqueue.entity.Counter;
import com.smartqueue.entity.Staff;
import com.smartqueue.exception.ConflictException;
import com.smartqueue.exception.ResourceNotFoundException;
import com.smartqueue.repository.BankBranchRepository;
import com.smartqueue.repository.BankServiceRepository;
import com.smartqueue.repository.CounterRepository;
import com.smartqueue.repository.StaffRepository;
import com.smartqueue.repository.TokenRepository;

@Service
public class CounterService {

    private final CounterRepository counterRepository;
    private final BankBranchRepository branchRepository;
    private final BankServiceRepository serviceRepository;
    private final StaffRepository staffRepository;
    private final TokenRepository tokenRepository;

    public CounterService(CounterRepository counterRepository, BankBranchRepository branchRepository,
                          BankServiceRepository serviceRepository, StaffRepository staffRepository,
                          TokenRepository tokenRepository) {
        this.counterRepository = counterRepository;
        this.branchRepository = branchRepository;
        this.serviceRepository = serviceRepository;
        this.staffRepository = staffRepository;
        this.tokenRepository = tokenRepository;
    }

    @Transactional(readOnly = true)
    public List<CounterResponse> list() {
        return counterRepository.findAllByOrderByBranchIdAscNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public CounterResponse create(CounterRequest request) {
        BankBranch branch = branchRepository.findById(request.branchId())
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
        String name = request.name().trim();
        if (counterRepository.existsByBranchIdAndName(branch.getId(), name)) {
            throw new ConflictException("This branch already has a counter named " + name);
        }
        Counter counter = new Counter();
        counter.setBranch(branch);
        apply(counter, request, name);
        return toResponse(counterRepository.save(counter));
    }

    @Transactional
    public CounterResponse update(Long id, CounterRequest request) {
        Counter counter = counterRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Counter not found"));
        String name = request.name().trim();
        if (!counter.getBranch().getId().equals(request.branchId())) {
            throw new ConflictException("A counter cannot be moved to another branch");
        }
        if (!counter.getName().equals(name) && counterRepository.existsByBranchIdAndName(request.branchId(), name)) {
            throw new ConflictException("This branch already has a counter named " + name);
        }
        apply(counter, request, name);
        if (!counter.isActive()) {
            unassignStaff(counter.getId());
        }
        return toResponse(counterRepository.save(counter));
    }

    /** Deletes an unused counter; a counter that already served tokens is deactivated to keep the history. */
    @Transactional
    public MessageResponse delete(Long id) {
        Counter counter = counterRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Counter not found"));
        unassignStaff(id);
        if (tokenRepository.existsByCounterId(id)) {
            counter.setActive(false);
            counterRepository.save(counter);
            return new MessageResponse("Counter has token history, so it was deactivated instead of deleted");
        }
        counterRepository.delete(counter);
        return new MessageResponse("Counter deleted");
    }

    private void unassignStaff(Long counterId) {
        staffRepository.findByCounterId(counterId).ifPresent(s -> {
            s.setCounter(null);
            staffRepository.save(s);
        });
    }

    private void apply(Counter counter, CounterRequest r, String name) {
        counter.setName(name);
        BankService service = null;
        if (r.serviceId() != null) {
            service = serviceRepository.findById(r.serviceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Service not found"));
        }
        counter.setService(service);
        counter.setActive(r.active() == null || r.active());
    }

    private CounterResponse toResponse(Counter c) {
        Optional<Staff> staff = staffRepository.findByCounterId(c.getId());
        return new CounterResponse(c.getId(), c.getBranch().getId(), c.getBranch().getName(), c.getName(),
                c.getService() == null ? null : c.getService().getId(),
                c.getService() == null ? null : c.getService().getName(), c.isActive(),
                staff.map(Staff::getId).orElse(null), staff.map(s -> s.getUser().getFullName()).orElse(null));
    }
}
