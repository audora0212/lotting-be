package com.audora.lotting_be;

import com.audora.lotting_be.model.Fee.Fee;
import com.audora.lotting_be.model.Fee.FeePerPhase;
import com.audora.lotting_be.model.customer.Customer;
import com.audora.lotting_be.model.customer.DepositHistory;
import com.audora.lotting_be.model.customer.Phase;
import com.audora.lotting_be.payload.response.LateFeeInfo;
import com.audora.lotting_be.repository.CustomerRepository;
import com.audora.lotting_be.repository.FeeRepository;
import com.audora.lotting_be.service.CustomerService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@Testcontainers
public class CustomerServiceIntegrationTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.jpa.show-sql", () -> "false");
    }

    @Autowired
    private CustomerService customerService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private FeeRepository feeRepository;

    @Test
    void createCustomer_buildsPhasesFromFeeAndCalculatesPlannedDates() {
        Fee fee = new Fee();
        fee.setGroupname("A");
        fee.setBatch("1");
        fee.setType("Type1");
        List<FeePerPhase> fpps = new ArrayList<>();
        FeePerPhase p1 = new FeePerPhase();
        p1.setPhaseNumber(1);
        p1.setPhasefee(1_000L);
        p1.setPhasedate("1달");
        p1.setFee(fee);
        fpps.add(p1);
        FeePerPhase p2 = new FeePerPhase();
        p2.setPhaseNumber(2);
        p2.setPhasefee(2_000L);
        p2.setPhasedate("2달");
        p2.setFee(fee);
        fpps.add(p2);
        fee.setFeePerPhases(fpps);
        feeRepository.save(fee);

        Customer customer = new Customer();
        customer.setId(1001);
        customer.setType("Type1");
        customer.setGroupname("A");
        customer.setBatch("1");
        customer.setRegisterdate(LocalDate.of(2024, 1, 10));

        Customer saved = customerService.createCustomer(customer, true);
        Assertions.assertNotNull(saved.getPhases());
        Assertions.assertEquals(2, saved.getPhases().size());

        Phase first = saved.getPhases().stream().filter(p -> p.getPhaseNumber() == 1).findFirst().orElseThrow();
        Assertions.assertEquals(LocalDate.of(2024, 2, 10), first.getPlanneddate());

        Phase second = saved.getPhases().stream().filter(p -> p.getPhaseNumber() == 2).findFirst().orElseThrow();
        Assertions.assertEquals(LocalDate.of(2024, 3, 10), second.getPlanneddate());
    }

    @Test
    void distributeDeposit_acrossPhases_and_updateStatus() {
        Fee fee = new Fee();
        fee.setGroupname("B");
        fee.setBatch("1");
        fee.setType("Type2");
        List<FeePerPhase> fpps = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
            FeePerPhase pp = new FeePerPhase();
            pp.setPhaseNumber(i);
            pp.setPhasefee(5_000L);
            pp.setPhasedate(i + "달");
            pp.setFee(fee);
            fpps.add(pp);
        }
        fee.setFeePerPhases(fpps);
        feeRepository.save(fee);

        Customer customer = new Customer();
        customer.setId(2001);
        customer.setType("Type2");
        customer.setGroupname("B");
        customer.setBatch("1");
        customer.setRegisterdate(LocalDate.of(2024, 1, 5));

        customer = customerService.createCustomer(customer, true);

        DepositHistory d1 = new DepositHistory();
        d1.setTransactionDateTime(LocalDateTime.of(2024, 2, 1, 12, 0));
        d1.setDepositAmount(7_000L);
        d1.setCustomer(customer);

        List<DepositHistory> histories = new ArrayList<>();
        histories.add(d1);
        customer.setDepositHistories(histories);

        customerService.recalculateEverything(customer);

        Phase phase1 = customer.getPhases().stream().filter(p -> p.getPhaseNumber() == 1).findFirst().orElseThrow();
        Phase phase2 = customer.getPhases().stream().filter(p -> p.getPhaseNumber() == 2).findFirst().orElseThrow();

        Assertions.assertEquals(5_000L, phase1.getCharged());
        Assertions.assertEquals(2_000L, phase2.getCharged());
        Assertions.assertTrue(customer.getStatus().getUnpaidammout() > 0);
    }

    @Test
    void lateFeeInfo_returnsEmptyLateFee_whenAllPaid() {
        Fee fee = new Fee();
        fee.setGroupname("C");
        fee.setBatch("1");
        fee.setType("Type3");
        List<FeePerPhase> fpps = new ArrayList<>();
        FeePerPhase pp = new FeePerPhase();
        pp.setPhaseNumber(1);
        pp.setPhasefee(3_000L);
        pp.setPhasedate("1달");
        pp.setFee(fee);
        fpps.add(pp);
        fee.setFeePerPhases(fpps);
        feeRepository.save(fee);

        Customer customer = new Customer();
        customer.setId(3001);
        customer.setType("Type3");
        customer.setGroupname("C");
        customer.setBatch("1");
        customer.setRegisterdate(LocalDate.now().minusMonths(2));

        customer = customerService.createCustomer(customer, true);

        DepositHistory d1 = new DepositHistory();
        d1.setTransactionDateTime(LocalDateTime.now().minusMonths(1));
        d1.setDepositAmount(3_000L);
        d1.setCustomer(customer);

        List<DepositHistory> histories = new ArrayList<>();
        histories.add(d1);
        customer.setDepositHistories(histories);

        customerService.recalculateEverything(customer);

        List<LateFeeInfo> infos = customerService.getLateFeeInfos(null, null);
        LateFeeInfo info = infos.stream().filter(i -> i.getId().equals(3001)).findFirst().orElseThrow();
        Assertions.assertEquals(0.0, info.getLateFee());
        Assertions.assertEquals(0L, info.getTotalOwed());
    }
}



