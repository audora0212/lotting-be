package com.audora.lotting_be.config;

import com.audora.lotting_be.model.customer.Customer;
import com.audora.lotting_be.model.customer.DepositHistory;
import com.audora.lotting_be.model.customer.minor.CustomerData;
import com.audora.lotting_be.model.manager.Manager;
import com.audora.lotting_be.repository.CustomerRepository;
import com.audora.lotting_be.repository.DepositHistoryRepository;
import com.audora.lotting_be.repository.ManagerRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

  private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

  @Autowired private ManagerRepository managerRepository;

  @Autowired private CustomerRepository customerRepository;

  @Autowired private DepositHistoryRepository depositHistoryRepository;

  @Autowired private PasswordEncoder passwordEncoder;

  @Bean
  public CommandLineRunner initDatabase() {
    return args -> {
      // admin 계정 생성 (있으면 삭제하고 새로 생성)
      managerRepository.findByUsername("admin").ifPresent(manager -> {
        managerRepository.delete(manager);
        logger.info("기존 관리자 계정(admin) 삭제");
      });
      
      Manager admin = new Manager();
      admin.setUsername("admin");
      admin.setPassword(passwordEncoder.encode("admin123"));
      Set<String> roles = new HashSet<>();
      roles.add("ROLE_ADMIN");
      admin.setRoles(roles);
      managerRepository.save(admin);
      logger.info("기본 관리자 계정(admin) 생성 완료 - ID: admin, PW: admin123");
      
      // 샘플 고객 5명 생성
      if (customerRepository.count() == 0) {
        Customer c1 = createSampleCustomer(1001, "김민수", "010-1234-5678", "kim@example.com");
        Customer c2 = createSampleCustomer(1002, "이지은", "010-2345-6789", "lee@example.com");
        Customer c3 = createSampleCustomer(1003, "박준형", "010-3456-7890", "park@example.com");
        Customer c4 = createSampleCustomer(1004, "최수진", "010-4567-8901", "choi@example.com");
        Customer c5 = createSampleCustomer(1005, "정현우", "010-5678-9012", "jung@example.com");
        logger.info("샘플 고객 5명 생성 완료");
        
        // 샘플 입출금 내역 생성
        createSampleDepositHistory(c1, "김민수", 5000000L, "국민은행");
        createSampleDepositHistory(c1, "김민수", 3000000L, "국민은행");
        createSampleDepositHistory(c2, "이지은", 10000000L, "신한은행");
        createSampleDepositHistory(c3, "박준형", 7000000L, "우리은행");
        createSampleDepositHistory(c3, "박준형", 2000000L, "우리은행");
        createSampleDepositHistory(c4, "최수진", 15000000L, "하나은행");
        createSampleDepositHistory(c5, "정현우", 8000000L, "농협은행");
        logger.info("샘플 입출금 내역 생성 완료");
      }
    };
  }
  
  private Customer createSampleCustomer(Integer id, String name, String phone, String email) {
    Customer customer = new Customer();
    customer.setId(id);
    
    CustomerData customerData = new CustomerData();
    customerData.setName(name);
    customerData.setPhone(phone);
    customerData.setEmail(email);
    customerData.setResnumfront(900101);
    customerData.setResnumback(1234567);
    customer.setCustomerData(customerData);
    
    customer.setCustomertype("일반");
    customer.setType("A");
    customer.setGroupname("101");
    customer.setBatch("1차");
    customer.setRegisterdate(LocalDate.now().minusDays(30));
    customer.setRegisterprice(200000000L);
    customer.setRegisterpath("온라인");
    
    Customer saved = customerRepository.save(customer);
    logger.info("샘플 고객 생성: {} ({})", name, id);
    return saved;
  }
  
  private void createSampleDepositHistory(Customer customer, String name, Long amount, String bank) {
    DepositHistory history = new DepositHistory();
    history.setCustomer(customer);
    history.setTransactionDateTime(LocalDateTime.now().minusDays((long) (Math.random() * 30)));
    history.setDescription("입금");
    history.setDetails(name + " 입금");
    history.setContractor(name);
    history.setDepositAmount(amount);
    history.setWithdrawnAmount(0L);
    history.setBalanceAfter(amount);
    history.setBranch(bank);
    history.setAccount("보통예금");
    history.setRemarks("샘플 입금 내역");
    
    depositHistoryRepository.save(history);
    logger.info("입출금 내역 생성: {} - {}원", name, amount);
  }
}

