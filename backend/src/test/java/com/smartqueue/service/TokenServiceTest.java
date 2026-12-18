package com.smartqueue.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.PlatformTransactionManager;

import com.smartqueue.dto.QueueEvent;
import com.smartqueue.entity.BankBranch;
import com.smartqueue.entity.BankService;
import com.smartqueue.entity.Customer;
import com.smartqueue.entity.Token;
import com.smartqueue.entity.TokenStatus;
import com.smartqueue.entity.User;
import com.smartqueue.exception.BadRequestException;
import com.smartqueue.exception.ResourceNotFoundException;
import com.smartqueue.repository.BankBranchRepository;
import com.smartqueue.repository.BankServiceRepository;
import com.smartqueue.repository.CustomerRepository;
import com.smartqueue.repository.TokenRepository;
import com.smartqueue.repository.TokenSequenceRepository;
import com.smartqueue.dto.TokenRequest;

class TokenServiceTest {

    private TokenRepository tokenRepository;
    private BankBranchRepository branchRepository;
    private BankServiceRepository serviceRepository;
    private TokenAssembler assembler;
    private QueueHistoryService historyService;
    private ApplicationEventPublisher publisher;
    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        tokenRepository = mock(TokenRepository.class);
        branchRepository = mock(BankBranchRepository.class);
        serviceRepository = mock(BankServiceRepository.class);
        assembler = mock(TokenAssembler.class);
        historyService = mock(QueueHistoryService.class);
        publisher = mock(ApplicationEventPublisher.class);
        tokenService = new TokenService(mock(CustomerRepository.class), branchRepository, serviceRepository,
                tokenRepository, mock(TokenSequenceRepository.class), mock(TokenSequenceInitializer.class), assembler,
                historyService, mock(NotificationService.class), publisher, mock(PlatformTransactionManager.class));
    }

    private Token tokenOf(String ownerEmail, TokenStatus status) {
        User user = new User();
        user.setEmail(ownerEmail);
        Customer customer = new Customer();
        customer.setUser(user);
        BankBranch branch = new BankBranch();
        branch.setId(1L);
        BankService service = new BankService();
        service.setId(2L);
        Token t = new Token();
        t.setId(10L);
        t.setTokenNumber("CD-001");
        t.setCustomer(customer);
        t.setBranch(branch);
        t.setService(service);
        t.setStatus(status);
        return t;
    }

    @Test
    void ownerCanCancelWaitingToken() {
        Token token = tokenOf("a@bank.com", TokenStatus.WAITING);
        when(tokenRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(token));
        when(tokenRepository.save(any(Token.class))).thenAnswer(inv -> inv.getArgument(0));

        tokenService.cancelToken("a@bank.com", 10L);

        assertEquals(TokenStatus.CANCELLED, token.getStatus());
        verify(historyService).log(any(), any(), any(), any(), any(), any());
        verify(publisher).publishEvent(any(QueueEvent.class));
    }

    @Test
    void otherCustomerCannotCancel() {
        Token token = tokenOf("a@bank.com", TokenStatus.WAITING);
        when(tokenRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(token));
        assertThrows(AccessDeniedException.class, () -> tokenService.cancelToken("b@bank.com", 10L));
        assertEquals(TokenStatus.WAITING, token.getStatus());
    }

    @Test
    void servingOrCompletedTokenCannotBeCancelled() {
        Token serving = tokenOf("a@bank.com", TokenStatus.SERVING);
        when(tokenRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(serving));
        assertThrows(BadRequestException.class, () -> tokenService.cancelToken("a@bank.com", 10L));
    }

    @Test
    void cancelUnknownTokenReturnsNotFound() {
        when(tokenRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> tokenService.cancelToken("a@bank.com", 99L));
    }

    @Test
    void customerCannotReadSomeoneElsesToken() {
        Token token = tokenOf("a@bank.com", TokenStatus.WAITING);
        when(tokenRepository.findById(10L)).thenReturn(Optional.of(token));
        assertThrows(AccessDeniedException.class, () -> tokenService.getToken(10L, "b@bank.com", false));
    }

    @Test
    void generateRejectsInactiveBranch() {
        BankBranch inactive = new BankBranch();
        inactive.setActive(false);
        when(branchRepository.findById(1L)).thenReturn(Optional.of(inactive));
        assertThrows(ResourceNotFoundException.class,
                () -> tokenService.generateToken("a@bank.com", new TokenRequest(1L, 2L)));
    }
}
