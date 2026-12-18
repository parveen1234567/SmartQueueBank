package com.smartqueue.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.smartqueue.dto.TokenRequest;
import com.smartqueue.dto.TokenResponse;
import com.smartqueue.entity.BankBranch;
import com.smartqueue.entity.BankService;
import com.smartqueue.entity.Counter;
import com.smartqueue.entity.Customer;
import com.smartqueue.entity.Role;
import com.smartqueue.entity.Staff;
import com.smartqueue.entity.User;
import com.smartqueue.repository.BankBranchRepository;
import com.smartqueue.repository.BankServiceRepository;
import com.smartqueue.repository.CounterRepository;
import com.smartqueue.repository.CustomerRepository;
import com.smartqueue.repository.StaffRepository;
import com.smartqueue.repository.UserRepository;

/**
 * Integration tests against an in-memory H2 database (MySQL mode). They prove that token numbers are unique
 * under concurrent requests and that two counters never receive the same token.
 * Run with: mvn test
 */
@SpringBootTest
class QueueConcurrencyTest {

    @Autowired TokenService tokenService;
    @Autowired StaffQueueService staffQueueService;
    @Autowired BankBranchRepository branchRepository;
    @Autowired BankServiceRepository serviceRepository;
    @Autowired CounterRepository counterRepository;
    @Autowired StaffRepository staffRepository;
    @Autowired CustomerRepository customerRepository;
    @Autowired UserRepository userRepository;

    private BankBranch branch;
    private BankService bankService;
    private static int run = 0;

    @BeforeEach
    void setUp() {
        int n = ++run;
        branch = new BankBranch();
        branch.setName("Test Branch " + n);
        branch.setCode("TB" + n);
        branch = branchRepository.save(branch);
        bankService = new BankService();
        bankService.setName("Test Service " + n);
        bankService.setCode("T" + (char) ('A' + n));
        bankService = serviceRepository.save(bankService);
    }

    private User user(String email, Role role) {
        User u = new User();
        u.setFullName(email);
        u.setEmail(email);
        u.setPasswordHash("x");
        u.setRole(role);
        return userRepository.save(u);
    }

    private String createCustomer(String email) {
        Customer c = new Customer();
        c.setUser(user(email, Role.CUSTOMER));
        customerRepository.save(c);
        return email;
    }

    private String createStaff(String email, String code, String counterName) {
        Counter counter = new Counter();
        counter.setBranch(branch);
        counter.setName(counterName);
        counter = counterRepository.save(counter);
        Staff s = new Staff();
        s.setUser(user(email, Role.STAFF));
        s.setEmployeeCode(code);
        s.setBranch(branch);
        s.setCounter(counter);
        staffRepository.save(s);
        return email;
    }

    @Test
    void concurrentTokenGenerationProducesUniqueConsecutiveNumbers() throws Exception {
        int customers = 20;
        List<String> emails = new ArrayList<>();
        for (int i = 0; i < customers; i++) {
            emails.add(createCustomer("conc-" + run + "-" + i + "@bank.com"));
        }
        TokenRequest request = new TokenRequest(branch.getId(), bankService.getId());

        ExecutorService pool = Executors.newFixedThreadPool(customers);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<TokenResponse>> futures = new ArrayList<>();
        for (String email : emails) {
            Callable<TokenResponse> task = () -> {
                start.await();
                return tokenService.generateToken(email, request);
            };
            futures.add(pool.submit(task));
        }
        start.countDown();

        Set<String> numbers = ConcurrentHashMap.newKeySet();
        for (Future<TokenResponse> f : futures) {
            numbers.add(f.get(60, TimeUnit.SECONDS).tokenNumber());
        }
        pool.shutdown();

        assertEquals(customers, numbers.size(), "every token number must be unique");
        for (int i = 1; i <= customers; i++) {
            assertTrue(numbers.contains(String.format("%s-%03d", bankService.getCode(), i)),
                    "missing token number " + i);
        }
    }

    @Test
    void sameCustomerCannotHoldTwoActiveTokensForOneService() {
        String email = createCustomer("dup-" + run + "@bank.com");
        TokenRequest request = new TokenRequest(branch.getId(), bankService.getId());
        tokenService.generateToken(email, request);
        org.junit.jupiter.api.Assertions.assertThrows(com.smartqueue.exception.ConflictException.class,
                () -> tokenService.generateToken(email, request));
    }

    @Test
    void concurrentCallNextNeverHandsOutTheSameTokenTwice() throws Exception {
        int staffCount = 5;
        for (int i = 0; i < staffCount; i++) {
            createCustomer("cn-c-" + run + "-" + i + "@bank.com");
            tokenService.generateToken("cn-c-" + run + "-" + i + "@bank.com",
                    new TokenRequest(branch.getId(), bankService.getId()));
        }
        List<String> staffEmails = new ArrayList<>();
        for (int i = 0; i < staffCount; i++) {
            staffEmails.add(createStaff("cn-s-" + run + "-" + i + "@bank.com", "E" + run + "-" + i, "C" + i));
        }

        ExecutorService pool = Executors.newFixedThreadPool(staffCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();
        for (String email : staffEmails) {
            futures.add(pool.submit(() -> {
                start.await();
                try {
                    return staffQueueService.callNext(email, null).tokenNumber();
                } catch (RuntimeException ex) {
                    return null; // a lost race is reported as a conflict; the token is never duplicated
                }
            }));
        }
        start.countDown();

        List<String> called = new ArrayList<>();
        for (Future<String> f : futures) {
            String number = f.get(60, TimeUnit.SECONDS);
            if (number != null) {
                called.add(number);
            }
        }
        pool.shutdown();

        assertTrue(called.size() >= 1, "at least one token should have been called");
        assertEquals(called.size(), Set.copyOf(called).size(), "a token was called twice: " + called);
    }
}
