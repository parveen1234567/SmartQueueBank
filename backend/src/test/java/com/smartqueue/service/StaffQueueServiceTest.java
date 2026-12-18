package com.smartqueue.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;

import com.smartqueue.dto.QueueEvent;
import com.smartqueue.entity.BankBranch;
import com.smartqueue.entity.BankService;
import com.smartqueue.entity.Counter;
import com.smartqueue.entity.Customer;
import com.smartqueue.entity.Staff;
import com.smartqueue.entity.Token;
import com.smartqueue.entity.TokenStatus;
import com.smartqueue.entity.User;
import com.smartqueue.exception.BadRequestException;
import com.smartqueue.exception.ConflictException;
import com.smartqueue.exception.ResourceNotFoundException;
import com.smartqueue.repository.CounterRepository;
import com.smartqueue.repository.StaffRepository;
import com.smartqueue.repository.TokenRepository;

class StaffQueueServiceTest {

    private StaffRepository staffRepository;
    private CounterRepository counterRepository;
    private TokenRepository tokenRepository;
    private ApplicationEventPublisher publisher;
    private StaffQueueService service;

    private Staff staff;
    private Counter counter;
    private BankBranch branch;
    private BankService bankService;

    @BeforeEach
    void setUp() {
        staffRepository = mock(StaffRepository.class);
        counterRepository = mock(CounterRepository.class);
        tokenRepository = mock(TokenRepository.class);
        publisher = mock(ApplicationEventPublisher.class);
        service = new StaffQueueService(staffRepository, counterRepository, tokenRepository, mock(TokenAssembler.class),
                mock(QueueHistoryService.class), mock(NotificationService.class), publisher);

        branch = new BankBranch();
        branch.setId(1L);
        bankService = new BankService();
        bankService.setId(3L);
        counter = new Counter();
        counter.setId(4L);
        counter.setName("Counter 1");
        counter.setBranch(branch);
        User staffUser = new User();
        staffUser.setEmail("staff@bank.com");
        staff = new Staff();
        staff.setId(8L);
        staff.setUser(staffUser);
        staff.setBranch(branch);
        staff.setCounter(counter);
        when(staffRepository.findByUserEmail("staff@bank.com")).thenReturn(Optional.of(staff));
        when(tokenRepository.save(any(Token.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Token waitingToken() {
        User cu = new User();
        cu.setId(20L);
        cu.setEmail("c@bank.com");
        Customer customer = new Customer();
        customer.setUser(cu);
        Token t = new Token();
        t.setId(30L);
        t.setTokenNumber("CD-001");
        t.setBranch(branch);
        t.setService(bankService);
        t.setCustomer(customer);
        t.setStatus(TokenStatus.WAITING);
        return t;
    }

    @Test
    void callNextAssignsOldestWaitingTokenToCounter() {
        Token waiting = waitingToken();
        when(counterRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(counter));
        when(tokenRepository.findFirstByCounterIdAndStatusInOrderByIdDesc(eq(4L), any())).thenReturn(Optional.empty());
        when(tokenRepository.lockNextWaiting(anyLong(), any(), any(Pageable.class))).thenReturn(List.of(waiting));

        service.callNext("staff@bank.com", null);

        assertEquals(TokenStatus.CALLED, waiting.getStatus());
        assertEquals(counter, waiting.getCounter());
        assertNotNull(waiting.getCalledAt());
        verify(publisher).publishEvent(any(QueueEvent.class));
    }

    @Test
    void callNextUsesRequestedServiceForAllServiceCounter() {
        Token waiting = waitingToken();
        when(counterRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(counter));
        when(tokenRepository.findFirstByCounterIdAndStatusInOrderByIdDesc(eq(4L), any())).thenReturn(Optional.empty());
        when(tokenRepository.lockNextWaitingForService(anyLong(), eq(3L), any(), any(Pageable.class)))
                .thenReturn(List.of(waiting));

        service.callNext("staff@bank.com", new com.smartqueue.dto.CallNextRequest(3L));

        assertEquals(TokenStatus.CALLED, waiting.getStatus());
    }

    @Test
    void callNextFailsWithoutCounter() {
        staff.setCounter(null);
        assertThrows(BadRequestException.class, () -> service.callNext("staff@bank.com", null));
    }

    @Test
    void callNextFailsWhenCounterAlreadyHoldsAToken() {
        Token current = waitingToken();
        current.setStatus(TokenStatus.CALLED);
        when(counterRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(counter));
        when(tokenRepository.findFirstByCounterIdAndStatusInOrderByIdDesc(eq(4L), any())).thenReturn(Optional.of(current));
        assertThrows(ConflictException.class, () -> service.callNext("staff@bank.com", null));
    }

    @Test
    void callNextFailsWhenQueueIsEmpty() {
        when(counterRepository.findByIdForUpdate(4L)).thenReturn(Optional.of(counter));
        when(tokenRepository.findFirstByCounterIdAndStatusInOrderByIdDesc(eq(4L), any())).thenReturn(Optional.empty());
        when(tokenRepository.lockNextWaiting(anyLong(), any(), any(Pageable.class))).thenReturn(List.of());
        assertThrows(ResourceNotFoundException.class, () -> service.callNext("staff@bank.com", null));
    }

    @Test
    void fullServiceLifecycleCalledServingCompleted() {
        Token token = waitingToken();
        token.setStatus(TokenStatus.CALLED);
        token.setCounter(counter);
        when(tokenRepository.findByIdForUpdate(30L)).thenReturn(Optional.of(token));

        service.start("staff@bank.com", 30L);
        assertEquals(TokenStatus.SERVING, token.getStatus());
        assertNotNull(token.getStartedAt());

        service.complete("staff@bank.com", 30L);
        assertEquals(TokenStatus.COMPLETED, token.getStatus());
        assertNotNull(token.getCompletedAt());
    }

    @Test
    void skipMarksCalledTokenAsSkipped() {
        Token token = waitingToken();
        token.setStatus(TokenStatus.CALLED);
        token.setCounter(counter);
        when(tokenRepository.findByIdForUpdate(30L)).thenReturn(Optional.of(token));
        service.skip("staff@bank.com", 30L);
        assertEquals(TokenStatus.SKIPPED, token.getStatus());
    }

    @Test
    void cannotCompleteTokenThatIsOnlyCalled() {
        Token token = waitingToken();
        token.setStatus(TokenStatus.CALLED);
        token.setCounter(counter);
        when(tokenRepository.findByIdForUpdate(30L)).thenReturn(Optional.of(token));
        assertThrows(BadRequestException.class, () -> service.complete("staff@bank.com", 30L));
    }

    @Test
    void staffCannotOperateOnTokenOfAnotherCounter() {
        Counter other = new Counter();
        other.setId(99L);
        Token token = waitingToken();
        token.setStatus(TokenStatus.CALLED);
        token.setCounter(other);
        when(tokenRepository.findByIdForUpdate(30L)).thenReturn(Optional.of(token));
        assertThrows(AccessDeniedException.class, () -> service.start("staff@bank.com", 30L));
    }
}
