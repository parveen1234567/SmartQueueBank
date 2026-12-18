package com.smartqueue.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Component;

import com.smartqueue.dto.TokenResponse;
import com.smartqueue.entity.Counter;
import com.smartqueue.entity.Token;
import com.smartqueue.entity.TokenStatus;
import com.smartqueue.repository.CounterRepository;
import com.smartqueue.repository.TokenRepository;

/** Converts a Token to the API response and calculates queue position and estimated waiting time. */
@Component
public class TokenAssembler {

    private final TokenRepository tokenRepository;
    private final CounterRepository counterRepository;

    public TokenAssembler(TokenRepository tokenRepository, CounterRepository counterRepository) {
        this.tokenRepository = tokenRepository;
        this.counterRepository = counterRepository;
    }

    /** Must be called inside a transaction because related entities are loaded lazily. */
    public TokenResponse toResponse(Token t) {
        Long branchId = t.getBranch().getId();
        Long serviceId = t.getService().getId();
        int ahead = 0;
        int position = 0;
        int wait = 0;
        if (t.getStatus() == TokenStatus.WAITING) {
            ahead = (int) tokenRepository.countByBranchIdAndServiceIdAndBusinessDateAndStatusAndSeqLessThan(
                    branchId, serviceId, t.getBusinessDate(), TokenStatus.WAITING, t.getSeq());
            position = ahead + 1;
            int counters = (int) Math.max(1, counterRepository.countServingCounters(branchId, serviceId));
            wait = (int) Math.ceil(ahead * (double) t.getService().getAvgServiceMinutes() / counters);
        }
        String nowServing = nowServing(branchId, serviceId, t.getBusinessDate());
        Counter c = t.getCounter();
        return new TokenResponse(t.getId(), t.getTokenNumber(), t.getStatus(), t.getBusinessDate(),
                branchId, t.getBranch().getName(), serviceId, t.getService().getName(), t.getService().getCode(),
                c == null ? null : c.getId(), c == null ? null : c.getName(),
                t.getCustomer().getUser().getFullName(), position, ahead, wait, nowServing,
                t.getCreatedAt(), t.getCalledAt(), t.getStartedAt(), t.getCompletedAt());
    }

    public List<TokenResponse> toResponses(List<Token> tokens) {
        return tokens.stream().map(this::toResponse).toList();
    }

    private String nowServing(Long branchId, Long serviceId, LocalDate date) {
        List<Token> serving = tokenRepository.findByBranchIdAndServiceIdAndBusinessDateAndStatusInOrderByCalledAtDesc(
                branchId, serviceId, date, List.of(TokenStatus.CALLED, TokenStatus.SERVING));
        return serving.isEmpty() ? null : serving.get(0).getTokenNumber();
    }
}
