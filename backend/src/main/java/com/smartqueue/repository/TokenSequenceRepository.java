package com.smartqueue.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.smartqueue.entity.TokenSequence;

import jakarta.persistence.LockModeType;

public interface TokenSequenceRepository extends JpaRepository<TokenSequence, Long> {

    boolean existsByBranchIdAndServiceIdAndBusinessDate(Long branchId, Long serviceId, LocalDate date);

    boolean existsByServiceId(Long serviceId);

    /** Row lock: concurrent token requests for the same branch/service/day are serialised here. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from TokenSequence s where s.branch.id = :branchId and s.service.id = :serviceId and s.businessDate = :date")
    Optional<TokenSequence> findForUpdate(@Param("branchId") Long branchId, @Param("serviceId") Long serviceId,
                                          @Param("date") LocalDate date);
}
