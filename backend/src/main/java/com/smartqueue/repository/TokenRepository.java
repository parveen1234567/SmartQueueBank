package com.smartqueue.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.smartqueue.entity.Token;
import com.smartqueue.entity.TokenStatus;

import jakarta.persistence.LockModeType;

public interface TokenRepository extends JpaRepository<Token, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Token t where t.id = :id")
    Optional<Token> findByIdForUpdate(@Param("id") Long id);

    /** Locks the next waiting token of the branch (any service), oldest first. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Token t where t.branch.id = :branchId and t.businessDate = :date "
            + "and t.status = com.smartqueue.entity.TokenStatus.WAITING order by t.id asc")
    List<Token> lockNextWaiting(@Param("branchId") Long branchId, @Param("date") LocalDate date, Pageable pageable);

    /** Locks the next waiting token of one service, oldest first. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Token t where t.branch.id = :branchId and t.service.id = :serviceId and t.businessDate = :date "
            + "and t.status = com.smartqueue.entity.TokenStatus.WAITING order by t.id asc")
    List<Token> lockNextWaitingForService(@Param("branchId") Long branchId, @Param("serviceId") Long serviceId,
                                          @Param("date") LocalDate date, Pageable pageable);

    List<Token> findByCustomerIdOrderByIdDesc(Long customerId);

    List<Token> findByCustomerIdAndStatusInOrderByIdDesc(Long customerId, Collection<TokenStatus> statuses);

    boolean existsByCustomerIdAndBranchIdAndServiceIdAndStatusIn(Long customerId, Long branchId, Long serviceId,
                                                                 Collection<TokenStatus> statuses);

    long countByBranchIdAndServiceIdAndBusinessDateAndStatusAndSeqLessThan(Long branchId, Long serviceId,
                                                                           LocalDate date, TokenStatus status, int seq);

    List<Token> findByBranchIdAndServiceIdAndBusinessDateAndStatusOrderBySeqAsc(Long branchId, Long serviceId,
                                                                               LocalDate date, TokenStatus status);

    List<Token> findByBranchIdAndServiceIdAndBusinessDateAndStatusInOrderByCalledAtDesc(Long branchId, Long serviceId,
                                                                                       LocalDate date,
                                                                                       Collection<TokenStatus> statuses);

    List<Token> findByBranchIdAndBusinessDateAndStatusOrderByIdAsc(Long branchId, LocalDate date, TokenStatus status);

    List<Token> findByBranchIdAndServiceIdAndBusinessDateAndStatusOrderByIdAsc(Long branchId, Long serviceId,
                                                                              LocalDate date, TokenStatus status);

    Optional<Token> findFirstByCounterIdAndStatusInOrderByIdDesc(Long counterId, Collection<TokenStatus> statuses);

    long countByCounterIdAndBusinessDateAndStatus(Long counterId, LocalDate date, TokenStatus status);

    List<Token> findByBusinessDateOrderByIdDesc(LocalDate date);

    List<Token> findByBusinessDateBetweenOrderByIdAsc(LocalDate from, LocalDate to);

    boolean existsByServiceId(Long serviceId);

    boolean existsByCounterId(Long counterId);
}
