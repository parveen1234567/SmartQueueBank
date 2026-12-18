package com.smartqueue.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartqueue.entity.BankBranch;

public interface BankBranchRepository extends JpaRepository<BankBranch, Long> {
    List<BankBranch> findByActiveTrueOrderByNameAsc();

    List<BankBranch> findAllByOrderByNameAsc();

    boolean existsByCode(String code);
}
