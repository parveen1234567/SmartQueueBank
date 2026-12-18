package com.smartqueue.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.smartqueue.entity.Counter;

import jakarta.persistence.LockModeType;

public interface CounterRepository extends JpaRepository<Counter, Long> {

    List<Counter> findAllByOrderByBranchIdAscNameAsc();

    boolean existsByBranchIdAndName(Long branchId, String name);

    boolean existsByServiceId(Long serviceId);

    long countByActiveTrue();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Counter c where c.id = :id")
    Optional<Counter> findByIdForUpdate(@Param("id") Long id);

    /** Active counters that have an active staff member and can serve the given service. */
    @Query("select count(c) from Counter c where c.active = true and c.branch.id = :branchId "
            + "and (c.service is null or c.service.id = :serviceId) "
            + "and exists (select s.id from Staff s where s.counter.id = c.id and s.user.active = true)")
    long countServingCounters(@Param("branchId") Long branchId, @Param("serviceId") Long serviceId);
}
