package com.smartqueue.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartqueue.dto.QueueSnapshot;
import com.smartqueue.entity.BankBranch;
import com.smartqueue.entity.BankService;
import com.smartqueue.entity.Token;
import com.smartqueue.entity.TokenStatus;
import com.smartqueue.exception.ResourceNotFoundException;
import com.smartqueue.repository.BankBranchRepository;
import com.smartqueue.repository.BankServiceRepository;
import com.smartqueue.repository.TokenRepository;

@Service
public class QueueService {

    private final TokenRepository tokenRepository;
    private final BankBranchRepository branchRepository;
    private final BankServiceRepository serviceRepository;

    public QueueService(TokenRepository tokenRepository, BankBranchRepository branchRepository,
                        BankServiceRepository serviceRepository) {
        this.tokenRepository = tokenRepository;
        this.branchRepository = branchRepository;
        this.serviceRepository = serviceRepository;
    }

    @Transactional(readOnly = true)
    public QueueSnapshot snapshot(Long branchId, Long serviceId) {
        BankBranch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
        BankService service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));
        return build(branch, service);
    }

    /** Snapshot of every active service queue of one branch. */
    @Transactional(readOnly = true)
    public List<QueueSnapshot> branchSnapshots(Long branchId) {
        BankBranch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
        List<QueueSnapshot> list = new ArrayList<>();
        for (BankService s : serviceRepository.findByActiveTrueOrderByIdAsc()) {
            list.add(build(branch, s));
        }
        return list;
    }

    /** Snapshot of every active queue of every active branch (admin monitoring). */
    @Transactional(readOnly = true)
    public List<QueueSnapshot> allSnapshots() {
        List<QueueSnapshot> list = new ArrayList<>();
        for (BankBranch b : branchRepository.findByActiveTrueOrderByNameAsc()) {
            for (BankService s : serviceRepository.findByActiveTrueOrderByIdAsc()) {
                list.add(build(b, s));
            }
        }
        return list;
    }

    private QueueSnapshot build(BankBranch branch, BankService service) {
        LocalDate today = LocalDate.now();
        List<Token> waiting = tokenRepository.findByBranchIdAndServiceIdAndBusinessDateAndStatusOrderBySeqAsc(
                branch.getId(), service.getId(), today, TokenStatus.WAITING);
        List<QueueSnapshot.Serving> serving = tokenRepository
                .findByBranchIdAndServiceIdAndBusinessDateAndStatusInOrderByCalledAtDesc(branch.getId(), service.getId(),
                        today, List.of(TokenStatus.CALLED, TokenStatus.SERVING))
                .stream()
                .map(t -> new QueueSnapshot.Serving(t.getTokenNumber(),
                        t.getCounter() == null ? null : t.getCounter().getName(), t.getStatus().name()))
                .toList();
        List<String> next = waiting.stream().limit(10).map(Token::getTokenNumber).toList();
        return new QueueSnapshot(branch.getId(), branch.getName(), service.getId(), service.getName(),
                service.getCode(), waiting.size(), service.getAvgServiceMinutes(), serving, next);
    }
}
