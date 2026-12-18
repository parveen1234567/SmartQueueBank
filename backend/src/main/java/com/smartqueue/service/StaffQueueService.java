package com.smartqueue.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartqueue.dto.CallNextRequest;
import com.smartqueue.dto.QueueEvent;
import com.smartqueue.dto.StaffQueueResponse;
import com.smartqueue.dto.TokenResponse;
import com.smartqueue.entity.Counter;
import com.smartqueue.entity.NotificationType;
import com.smartqueue.entity.Staff;
import com.smartqueue.entity.Token;
import com.smartqueue.entity.TokenStatus;
import com.smartqueue.exception.BadRequestException;
import com.smartqueue.exception.ConflictException;
import com.smartqueue.exception.ResourceNotFoundException;
import com.smartqueue.repository.CounterRepository;
import com.smartqueue.repository.StaffRepository;
import com.smartqueue.repository.TokenRepository;

/** Queue operations performed by bank staff at a counter. */
@Service
public class StaffQueueService {

    private static final List<TokenStatus> IN_PROGRESS = List.of(TokenStatus.CALLED, TokenStatus.SERVING);

    private final StaffRepository staffRepository;
    private final CounterRepository counterRepository;
    private final TokenRepository tokenRepository;
    private final TokenAssembler assembler;
    private final QueueHistoryService historyService;
    private final NotificationService notificationService;
    private final ApplicationEventPublisher eventPublisher;

    public StaffQueueService(StaffRepository staffRepository, CounterRepository counterRepository,
                             TokenRepository tokenRepository, TokenAssembler assembler,
                             QueueHistoryService historyService, NotificationService notificationService,
                             ApplicationEventPublisher eventPublisher) {
        this.staffRepository = staffRepository;
        this.counterRepository = counterRepository;
        this.tokenRepository = tokenRepository;
        this.assembler = assembler;
        this.historyService = historyService;
        this.notificationService = notificationService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public StaffQueueResponse getQueue(String email) {
        Staff staff = findStaff(email);
        Counter counter = staff.getCounter();
        Long branchId = staff.getBranch().getId();
        if (counter == null) {
            return new StaffQueueResponse(staff.getUser().getFullName(), staff.getEmployeeCode(), branchId,
                    staff.getBranch().getName(), null, null, null, null, null, List.of(), 0, 0, 0);
        }
        LocalDate today = LocalDate.now();
        List<Token> waiting = counter.getService() == null
                ? tokenRepository.findByBranchIdAndBusinessDateAndStatusOrderByIdAsc(branchId, today, TokenStatus.WAITING)
                : tokenRepository.findByBranchIdAndServiceIdAndBusinessDateAndStatusOrderByIdAsc(branchId,
                        counter.getService().getId(), today, TokenStatus.WAITING);
        TokenResponse current = tokenRepository.findFirstByCounterIdAndStatusInOrderByIdDesc(counter.getId(), IN_PROGRESS)
                .map(assembler::toResponse).orElse(null);
        return new StaffQueueResponse(staff.getUser().getFullName(), staff.getEmployeeCode(), branchId,
                staff.getBranch().getName(), counter.getId(), counter.getName(),
                counter.getService() == null ? null : counter.getService().getId(),
                counter.getService() == null ? null : counter.getService().getName(),
                current, assembler.toResponses(waiting), waiting.size(),
                tokenRepository.countByCounterIdAndBusinessDateAndStatus(counter.getId(), today, TokenStatus.COMPLETED),
                tokenRepository.countByCounterIdAndBusinessDateAndStatus(counter.getId(), today, TokenStatus.SKIPPED));
    }

    /**
     * Calls the next waiting token. The counter row is locked first (a staff member cannot hold two tokens), then
     * the token row is locked with SELECT ... FOR UPDATE so two counters can never receive the same token.
     */
    @Transactional
    public TokenResponse callNext(String email, CallNextRequest request) {
        Staff staff = findStaff(email);
        if (staff.getCounter() == null) {
            throw new BadRequestException("You are not assigned to a counter. Please contact the branch manager.");
        }
        Counter counter = counterRepository.findByIdForUpdate(staff.getCounter().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Counter not found"));
        if (!counter.isActive()) {
            throw new BadRequestException("Your counter is not active");
        }
        tokenRepository.findFirstByCounterIdAndStatusInOrderByIdDesc(counter.getId(), IN_PROGRESS).ifPresent(t -> {
            throw new ConflictException("Finish or skip token " + t.getTokenNumber() + " before calling the next one");
        });

        Long branchId = counter.getBranch().getId();
        LocalDate today = LocalDate.now();
        Long serviceId = counter.getService() != null ? counter.getService().getId()
                : (request == null ? null : request.serviceId());
        List<Token> next = serviceId == null
                ? tokenRepository.lockNextWaiting(branchId, today, PageRequest.of(0, 1))
                : tokenRepository.lockNextWaitingForService(branchId, serviceId, today, PageRequest.of(0, 1));
        if (next.isEmpty()) {
            throw new ResourceNotFoundException("There are no waiting customers in the queue");
        }

        Token token = next.get(0);
        token.setStatus(TokenStatus.CALLED);
        token.setCounter(counter);
        token.setCalledAt(LocalDateTime.now());
        Token saved = tokenRepository.save(token);

        historyService.log(saved, TokenStatus.WAITING, TokenStatus.CALLED, counter, staff.getUser(),
                "Called to " + counter.getName());
        String message = "Token " + saved.getTokenNumber() + " is now being called. Please go to " + counter.getName() + ".";
        notificationService.create(saved.getCustomer().getUser(), saved, NotificationType.TOKEN_CALLED, message);
        publish("TOKEN_CALLED", saved, message);
        return assembler.toResponse(saved);
    }

    @Transactional
    public TokenResponse start(String email, Long tokenId) {
        Staff staff = findStaff(email);
        Token token = loadOwnedToken(staff, tokenId);
        requireStatus(token, TokenStatus.CALLED, "start serving");
        token.setStatus(TokenStatus.SERVING);
        token.setStartedAt(LocalDateTime.now());
        return finish(staff, token, TokenStatus.CALLED, "TOKEN_STARTED", "Service started",
                "Your service has started at " + token.getCounter().getName() + ".");
    }

    @Transactional
    public TokenResponse complete(String email, Long tokenId) {
        Staff staff = findStaff(email);
        Token token = loadOwnedToken(staff, tokenId);
        requireStatus(token, TokenStatus.SERVING, "complete");
        token.setStatus(TokenStatus.COMPLETED);
        token.setCompletedAt(LocalDateTime.now());
        return finish(staff, token, TokenStatus.SERVING, "TOKEN_COMPLETED", "Service completed",
                "Your service for token " + token.getTokenNumber() + " is complete. Thank you for visiting.");
    }

    @Transactional
    public TokenResponse skip(String email, Long tokenId) {
        Staff staff = findStaff(email);
        Token token = loadOwnedToken(staff, tokenId);
        requireStatus(token, TokenStatus.CALLED, "skip");
        token.setStatus(TokenStatus.SKIPPED);
        token.setCompletedAt(LocalDateTime.now());
        notificationService.create(token.getCustomer().getUser(), token, NotificationType.SYSTEM,
                "Token " + token.getTokenNumber() + " was skipped because you were not present at the counter. "
                        + "Please generate a new token if you still need service.");
        return finish(staff, token, TokenStatus.CALLED, "TOKEN_SKIPPED", "Skipped - customer absent",
                "Token " + token.getTokenNumber() + " was skipped because you were not at the counter.");
    }

    private TokenResponse finish(Staff staff, Token token, TokenStatus from, String eventType, String note, String message) {
        Token saved = tokenRepository.save(token);
        historyService.log(saved, from, saved.getStatus(), saved.getCounter(), staff.getUser(), note);
        publish(eventType, saved, message);
        return assembler.toResponse(saved);
    }

    private void publish(String type, Token token, String message) {
        eventPublisher.publishEvent(new QueueEvent(type, token.getBranch().getId(), token.getService().getId(),
                token.getId(), token.getTokenNumber(), token.getCustomer().getUser().getId(), message));
    }

    private Staff findStaff(String email) {
        return staffRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Staff profile not found"));
    }

    private Token loadOwnedToken(Staff staff, Long tokenId) {
        Token token = tokenRepository.findByIdForUpdate(tokenId)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found"));
        if (staff.getCounter() == null || token.getCounter() == null
                || !token.getCounter().getId().equals(staff.getCounter().getId())) {
            throw new AccessDeniedException("This token is not assigned to your counter");
        }
        return token;
    }

    private void requireStatus(Token token, TokenStatus expected, String action) {
        if (token.getStatus() != expected) {
            throw new BadRequestException("Cannot " + action + " a token with status " + token.getStatus()
                    + " (expected " + expected + ")");
        }
    }
}
