package com.smartqueue.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartqueue.entity.QueueHistory;

public interface QueueHistoryRepository extends JpaRepository<QueueHistory, Long> {
    List<QueueHistory> findByTokenIdOrderByIdAsc(Long tokenId);
}
