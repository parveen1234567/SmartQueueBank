
package com.smartqueue.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final StaffRepository staffRepository;
    private final BankBranchRepository branchRepository;
    private final BankServiceRepository serviceRepository;
    private final CounterRepository counterRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    public DataInitializer(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            StaffRepository staffRepository,
            BankBranchRepository branchRepository,
            BankServiceRepository serviceRepository,
            CounterRepository counterRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.staffRepository = staffRepository;
        this.branchRepository = branchRepository;
        this.serviceRepository = serviceRepository;
        this.counterRepository = counterRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {

        if (!seedEnabled || userRepository.count() > 0) {
            log.info("Demo data seeding skipped.");
            return;
        }

        // Create main branch
        BankBranch branch = new BankBranch();

        branch.setName("Main Branch");
        branch.setCode("BR001");
        branch.setAddress("MG Road");
        branch.setCity("Hyderabad");

        branch = branchRepository.save(branch);

        // Create banking services
        String[][] services = {
            {"Cash Deposit", "CD",
                "Deposit cash into an account", "4"},
            {"Cash Withdrawal", "CW",
                "Withdraw cash from an account", "4"},
            {"Cheque Deposit", "CH",
                "Deposit a cheque for clearing", "5"},
            {"Passbook Update", "PB",
                "Print transactions in the passbook", "3"},
            {"Account Enquiry", "AE",
                "Questions about account details and balance", "6"},
            {"New Account Opening", "NA",
                "Open a new savings or current account", "20"},
            {"General Banking Services", "GB",
                "Any other banking assistance", "8"}
        };

        BankService newAccount = null;

        for (String[] s : services) {

            BankService svc = new BankService();

            svc.setName(s[0]);
            svc.setCode(s[1]);
            svc.setDescription(s[2]);
            svc.setAvgServiceMinutes(
                Integer.parseInt(s[3])
            );

            svc = serviceRepository.save(svc);

            if ("NA".equals(s[1])) {
                newAccount = svc;
            }
        }

        // Create counters
        Counter c1 = counter(branch, "Counter 1", null);
        Counter c2 = counter(branch, "Counter 2", null);
        Counter c3 = counter(branch, "Counter 3", newAccount);

        counter(branch, "Counter 4", null);

        // Create admin
        createUser(
            "Branch Manager",
            "admin@smartqueue.com",
            "Admin@123",
            Role.ADMIN
        );

        // Create staff
        staff(
            "Ravi Kumar",
            "staff1@smartqueue.com",
            "EMP001",
            branch,
            c1
        );

        staff(
            "Anita Sharma",
            "staff2@smartqueue.com",
            "EMP002",
            branch,
            c2
        );

        staff(
            "Suresh Reddy",
            "staff3@smartqueue.com",
            "EMP003",
            branch,
            c3
        );

        // Create demo customer
        User customerUser = createUser(
            "Demo Customer",
            "customer@smartqueue.com",
            "Customer@123",
            Role.CUSTOMER
        );

        Customer customer = new Customer();
        customer.setUser(customerUser);

        customerRepository.save(customer);

        log.info("Demo data created successfully.");
    }

    private Counter counter(
            BankBranch branch,
            String name,
            BankService service) {

        Counter c = new Counter();

        c.setBranch(branch);
        c.setName(name);
        c.setService(service);

        return counterRepository.save(c);
    }

    private User createUser(
            String name,
            String email,
            String password,
            Role role) {

        User u = new User();

        u.setFullName(name);
        u.setEmail(email);
        u.setPasswordHash(
            passwordEncoder.encode(password)
        );
        u.setRole(role);

        u.setActive(true);

        return userRepository.save(u);
    }

    private void staff(
            String name,
            String email,
            String code,
            BankBranch branch,
            Counter counter) {

        User user = createUser(
            name,
            email,
            "Staff@123",
            Role.STAFF
        );

        Staff s = new Staff();

        s.setUser(user);
        s.setEmployeeCode(code);
        s.setBranch(branch);
        s.setCounter(counter);

        staffRepository.save(s);
    }
}
