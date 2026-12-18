package com.smartqueue.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.smartqueue.dto.QueueEvent;
import com.smartqueue.dto.TokenRequest;
import com.smartqueue.dto.TokenResponse;
import com.smartqueue.entity.BankBranch;
import com.smartqueue.entity.BankService;
import com.smartqueue.entity.Customer;
import com.smartqueue.entity.NotificationType;
import com.smartqueue.entity.Token;
import com.smartqueue.entity.TokenSequence;
import com.smartqueue.entity.TokenStatus;
import com.smartqueue.exception.BadRequestException;
import com.smartqueue.exception.ConflictException;
import com.smartqueue.exception.ResourceNotFoundException;
import com.smartqueue.repository.BankBranchRepository;
import com.smartqueue.repository.BankServiceRepository;
import com.smartqueue.repository.CustomerRepository;
import com.smartqueue.repository.TokenRepository;
import com.smartqueue.repository.TokenSequenceRepository;

@Service
public class TokenService {

    private static final List<TokenStatus> ACTIVE = List.of(TokenStatus.WAITING, TokenStatus.CALLED, TokenStatus.SERVING);

    private final CustomerRepository customerRepository;
    private final BankBranchRepository branchRepository;
    private final BankServiceRepository serviceRepository;
    private final TokenRepository tokenRepository;
    private final TokenSequenceRepository sequenceRepository;
    private final TokenSequenceInitializer sequenceInitializer;
    private final TokenAssembler assembler;
    private final QueueHistoryService historyService;
    private final NotificationService notificationService;
    private final ApplicationEventPublisher eventPublisher;
    private final TransactionTemplate transactionTemplate;

    @Value("${app.queue.approaching-threshold:3}")
    private int approachingThreshold;

    public TokenService(CustomerRepository customerRepository, BankBranchRepository branchRepository,
                        BankServiceRepository serviceRepository, TokenRepository tokenRepository,
                        TokenSequenceRepository sequenceRepository, TokenSequenceInitializer sequenceInitializer,
                        TokenAssembler assembler, QueueHistoryService historyService,
                        NotificationService notificationService, ApplicationEventPublisher eventPublisher,
                        PlatformTransactionManager transactionManager) {
        this.customerRepository = customerRepository;
        this.branchRepository = branchRepository;
        this.serviceRepository = serviceRepository;
        this.tokenRepository = tokenRepository;
        this.sequenceRepository = sequenceRepository;
        this.sequenceInitializer = sequenceInitializer;
        this.assembler = assembler;
        this.historyService = historyService;
        this.notificationService = notificationService;
        this.eventPublisher = eventPublisher;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    /**
     * Generates a token. Not annotated with @Transactional on purpose: the daily sequence row is created in its
     * own short transaction first, then the token is created in a second transaction that holds a row lock on
     * the sequence. That lock makes the next number unique even under heavy concurrency.
     */
    public TokenResponse generateToken(String email, TokenRequest request) {
        LocalDate today = LocalDate.now();
        branchRepository.findById(request.branchId()).filter(BankBranch::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found or not active"));
        serviceRepository.findById(request.serviceId()).filter(BankService::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found or not active"));
        try {
            sequenceInitializer.ensureExists(request.branchId(), request.serviceId(), today);
        } catch (DataIntegrityViolationException ignored) {
            // another request created the row at the same moment - that is fine
        }
        return transactionTemplate.execute(status -> createToken(email, request, today));
    }

    private TokenResponse createToken(String email, TokenRequest request, LocalDate today) {
        Customer customer = customerRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
        BankBranch branch = branchRepository.findById(request.branchId())
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));
        BankService service = serviceRepository.findById(request.serviceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));

        if (tokenRepository.existsByCustomerIdAndBranchIdAndServiceIdAndStatusIn(
                customer.getId(), branch.getId(), service.getId(), ACTIVE)) {
            throw new ConflictException("You already have an active token for " + service.getName() + " at this branch");
        }

        TokenSequence sequence = sequenceRepository.findForUpdate(branch.getId(), service.getId(), today)
                .orElseThrow(() -> new IllegalStateException("Token sequence missing"));
        int next = sequence.getLastValue() + 1;
        sequence.setLastValue(next);
        sequenceRepository.save(sequence);

        Token token = new Token();
        token.setTokenNumber(String.format("%s-%03d", service.getCode(), next));
        token.setSeq(next);
        token.setBusinessDate(today);
        token.setBranch(branch);
        token.setService(service);
        token.setCustomer(customer);
        token.setStatus(TokenStatus.WAITING);
        token.setCreatedAt(LocalDateTime.now());
        Token saved = tokenRepository.save(token);

        long ahead = tokenRepository.countByBranchIdAndServiceIdAndBusinessDateAndStatusAndSeqLessThan(
                branch.getId(), service.getId(), today, TokenStatus.WAITING, next);
        if (ahead < approachingThreshold) {
            // The customer is already close to the front, so the "token generated" message is enough.
            saved.setApproachNotified(true);
        }

        historyService.log(saved, null, TokenStatus.WAITING, null, customer.getUser(), "Token generated");
        TokenResponse response = assembler.toResponse(saved);
        String message = "Your token " + saved.getTokenNumber() + " for " + service.getName() + " at "
                + branch.getName() + " has been generated. People ahead of you: " + response.peopleAhead()
                + ". Estimated waiting time: " + response.estimatedWaitMinutes() + " minutes.";
        notificationService.create(customer.getUser(), saved, NotificationType.TOKEN_GENERATED, message);
        eventPublisher.publishEvent(new QueueEvent("TOKEN_GENERATED", branch.getId(), service.getId(), saved.getId(),
                saved.getTokenNumber(), null, null));
        return response;
    }

    @Transactional
    public TokenResponse cancelToken(String email, Long tokenId) {
        Token token = tokenRepository.findByIdForUpdate(tokenId)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found"));
        if (!token.getCustomer().getUser().getEmail().equals(email)) {
            throw new AccessDeniedException("You can only cancel your own token");
        }
        if (token.getStatus() != TokenStatus.WAITING && token.getStatus() != TokenStatus.CALLED) {
            throw new BadRequestException("Only waiting or called tokens can be cancelled (current status: "
                    + token.getStatus() + ")");
        }
        TokenStatus from = token.getStatus();
        token.setStatus(TokenStatus.CANCELLED);
        Token saved = tokenRepository.save(token);
        historyService.log(saved, from, TokenStatus.CANCELLED, saved.getCounter(), saved.getCustomer().getUser(),
                "Cancelled by customer");
        eventPublisher.publishEvent(new QueueEvent("TOKEN_CANCELLED", saved.getBranch().getId(),
                saved.getService().getId(), saved.getId(), saved.getTokenNumber(), null, null));
        return assembler.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TokenResponse> myTokens(String email) {
        Customer customer = findCustomer(email);
        return assembler.toResponses(tokenRepository.findByCustomerIdOrderByIdDesc(customer.getId()));
    }

    @Transactional(readOnly = true)
    public List<TokenResponse> myActiveTokens(String email) {
        Customer customer = findCustomer(email);
        return assembler.toResponses(tokenRepository.findByCustomerIdAndStatusInOrderByIdDesc(customer.getId(), ACTIVE));
    }

    /** Customers may only read their own tokens; staff and admin may read any token. */
    @Transactional(readOnly = true)
    public TokenResponse getToken(Long id, String email, boolean privileged) {
        Token token = tokenRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Token not found"));
        if (!privileged && !token.getCustomer().getUser().getEmail().equals(email)) {
            throw new AccessDeniedException("You can only view your own token");
        }
        return assembler.toResponse(token);
    }

    /** Admin monitoring list; every filter is optional and the date defaults to today. */
    @Transactional(readOnly = true)
    public List<TokenResponse> adminList(LocalDate date, TokenStatus status, Long serviceId) {
        LocalDate day = date == null ? LocalDate.now() : date;
        return tokenRepository.findByBusinessDateOrderByIdDesc(day).stream()
                .filter(t -> status == null || t.getStatus() == status)
                .filter(t -> serviceId == null || t.getService().getId().equals(serviceId))
                .map(assembler::toResponse)
                .toList();
    }

    private Customer findCustomer(String email) {
        return customerRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
    }
}
