package com.smartqueue.service;

import java.util.List;
import java.util.Objects;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartqueue.dto.MessageResponse;
import com.smartqueue.dto.StaffRequest;
import com.smartqueue.dto.StaffResponse;
import com.smartqueue.entity.BankBranch;
import com.smartqueue.entity.Counter;
import com.smartqueue.entity.Role;
import com.smartqueue.entity.Staff;
import com.smartqueue.entity.User;
import com.smartqueue.exception.BadRequestException;
import com.smartqueue.exception.ConflictException;
import com.smartqueue.exception.ResourceNotFoundException;
import com.smartqueue.repository.BankBranchRepository;
import com.smartqueue.repository.CounterRepository;
import com.smartqueue.repository.StaffRepository;
import com.smartqueue.repository.UserRepository;

/** Admin operations on staff accounts and their counter assignment. */
@Service
public class StaffService {

    private final StaffRepository staffRepository;
    private final UserRepository userRepository;
    private final BankBranchRepository branchRepository;
    private final CounterRepository counterRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffService(StaffRepository staffRepository, UserRepository userRepository,
                        BankBranchRepository branchRepository, CounterRepository counterRepository,
                        PasswordEncoder passwordEncoder) {
        this.staffRepository = staffRepository;
        this.userRepository = userRepository;
        this.branchRepository = branchRepository;
        this.counterRepository = counterRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> list() {
        return staffRepository.findAllByOrderByIdDesc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public StaffResponse create(StaffRequest request) {
        if (request.password() == null || request.password().isBlank()) {
            throw new BadRequestException("Password is required when registering staff");
        }
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        String code = request.employeeCode().trim().toUpperCase();
        if (staffRepository.existsByEmployeeCode(code)) {
            throw new ConflictException("Employee code already exists");
        }
        BankBranch branch = branchRepository.findById(request.branchId())
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setPhone(blankToNull(request.phone()));
        user.setRole(Role.STAFF);
        user.setActive(request.active() == null || request.active());
        User savedUser = userRepository.save(user);

        Staff staff = new Staff();
        staff.setUser(savedUser);
        staff.setEmployeeCode(code);
        staff.setBranch(branch);
        staff.setCounter(resolveCounter(staff, request.counterId()));
        return toResponse(staffRepository.save(staff));
    }

    @Transactional
    public StaffResponse update(Long id, StaffRequest request) {
        Staff staff = staffRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Staff not found"));
        User user = staff.getUser();
        String email = request.email().trim().toLowerCase();
        if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        String code = request.employeeCode().trim().toUpperCase();
        if (!staff.getEmployeeCode().equals(code) && staffRepository.existsByEmployeeCode(code)) {
            throw new ConflictException("Employee code already exists");
        }
        BankBranch branch = branchRepository.findById(request.branchId())
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));

        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPhone(blankToNull(request.phone()));
        if (request.password() != null && !request.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        user.setActive(request.active() == null || request.active());
        userRepository.save(user);

        staff.setEmployeeCode(code);
        staff.setBranch(branch);
        Counter counter = user.isActive() ? resolveCounter(staff, request.counterId()) : null;
        staff.setCounter(counter);
        return toResponse(staffRepository.save(staff));
    }

    @Transactional
    public StaffResponse assignCounter(Long id, Long counterId) {
        Staff staff = staffRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Staff not found"));
        if (!staff.getUser().isActive()) {
            throw new BadRequestException("Cannot assign a counter to an inactive staff member");
        }
        staff.setCounter(resolveCounter(staff, counterId));
        return toResponse(staffRepository.save(staff));
    }

    /** Staff accounts are never hard-deleted because tokens and history reference them. */
    @Transactional
    public MessageResponse deactivate(Long id) {
        Staff staff = staffRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Staff not found"));
        staff.getUser().setActive(false);
        userRepository.save(staff.getUser());
        staff.setCounter(null);
        staffRepository.save(staff);
        return new MessageResponse("Staff member deactivated and unassigned from the counter");
    }

    private Counter resolveCounter(Staff staff, Long counterId) {
        if (counterId == null) {
            return null;
        }
        Counter counter = counterRepository.findById(counterId)
                .orElseThrow(() -> new ResourceNotFoundException("Counter not found"));
        if (!counter.getBranch().getId().equals(staff.getBranch().getId())) {
            throw new BadRequestException("The counter belongs to a different branch");
        }
        if (!counter.isActive()) {
            throw new BadRequestException("The counter is not active");
        }
        staffRepository.findByCounterId(counterId)
                .filter(other -> !Objects.equals(other.getId(), staff.getId()))
                .ifPresent(other -> {
                    throw new ConflictException(counter.getName() + " is already assigned to " + other.getUser().getFullName());
                });
        return counter;
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private StaffResponse toResponse(Staff s) {
        Counter c = s.getCounter();
        return new StaffResponse(s.getId(), s.getUser().getId(), s.getUser().getFullName(), s.getUser().getEmail(),
                s.getUser().getPhone(), s.getEmployeeCode(), s.getBranch().getId(), s.getBranch().getName(),
                c == null ? null : c.getId(), c == null ? null : c.getName(), s.getUser().isActive());
    }
}
