package com.smartqueue.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartqueue.entity.BankService;

public interface BankServiceRepository extends JpaRepository<BankService, Long> {
    List<BankService> findByActiveTrueOrderByIdAsc();

    List<BankService> findAllByOrderByIdAsc();

    boolean existsByCode(String code);

    boolean existsByName(String name);
}
