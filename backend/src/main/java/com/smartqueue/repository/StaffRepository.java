package com.smartqueue.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartqueue.entity.Staff;

public interface StaffRepository extends JpaRepository<Staff, Long> {
    Optional<Staff> findByUserEmail(String email);

    Optional<Staff> findByCounterId(Long counterId);

    boolean existsByEmployeeCode(String employeeCode);

    List<Staff> findAllByOrderByIdDesc();

    long countByCounterIsNotNull();
}
