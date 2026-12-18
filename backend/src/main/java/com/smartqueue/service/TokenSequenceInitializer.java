package com.smartqueue.service;

import java.time.LocalDate;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.smartqueue.entity.TokenSequence;
import com.smartqueue.repository.BankBranchRepository;
import com.smartqueue.repository.BankServiceRepository;
import com.smartqueue.repository.TokenSequenceRepository;

/**
 * Creates the daily counter row for a branch/service pair in its own short transaction.
 * If two requests race to create it, the unique constraint rejects one insert; the caller ignores that
 * and then locks the row that exists.
 */
@Component
public class TokenSequenceInitializer {

    private final TokenSequenceRepository sequenceRepository;
    private final BankBranchRepository branchRepository;
    private final BankServiceRepository serviceRepository;

    public TokenSequenceInitializer(TokenSequenceRepository sequenceRepository, BankBranchRepository branchRepository,
                                    BankServiceRepository serviceRepository) {
        this.sequenceRepository = sequenceRepository;
        this.branchRepository = branchRepository;
        this.serviceRepository = serviceRepository;
    }

    @Transactional
    public void ensureExists(Long branchId, Long serviceId, LocalDate date) {
        if (sequenceRepository.existsByBranchIdAndServiceIdAndBusinessDate(branchId, serviceId, date)) {
            return;
        }
        TokenSequence sequence = new TokenSequence();
        sequence.setBranch(branchRepository.getReferenceById(branchId));
        sequence.setService(serviceRepository.getReferenceById(serviceId));
        sequence.setBusinessDate(date);
        sequence.setLastValue(0);
        sequenceRepository.saveAndFlush(sequence);
    }
}
