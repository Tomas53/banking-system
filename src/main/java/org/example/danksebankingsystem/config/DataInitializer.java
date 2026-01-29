package org.example.danksebankingsystem.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.danksebankingsystem.dto.AddressDTO;
import org.example.danksebankingsystem.dto.CustomerDTO;
import org.example.danksebankingsystem.enums.CustomerType;
import org.example.danksebankingsystem.model.Account;
import org.example.danksebankingsystem.repository.AccountRepository;
import org.example.danksebankingsystem.service.AccountAssignmentService;
import org.example.danksebankingsystem.service.CustomerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final CustomerService customerService;
    private final AccountRepository accountRepository;
    private final AccountAssignmentService accountAssignmentService;

    @Override
    public void run(String... args) {
        log.info("Initializing test data...");

        AddressDTO address1 = AddressDTO.builder()
                .street("Main Street")
                .houseNumber("123")
                .apartmentNumber("4B")
                .city("Vilnius")
                .postalCode("11000")
                .country("Lithuania")
                .isPrimary(true)
                .build();

        CustomerDTO customer1DTO = CustomerDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phoneNumber("+37067787677")
                .dateOfBirth(LocalDate.of(1989, 5, 15))
                .isActive(true)
                .customerType(CustomerType.INDIVIDUAL)
                .nationalId("123456/7890")
                .addresses(Set.of(address1))
                .build();

        AddressDTO address2 = AddressDTO.builder()
                .street("Business Avenue")
                .houseNumber("456")
                .city("Brno")
                .postalCode("60200")
                .country("Czech Republic")
                .isPrimary(true)
                .build();

        AddressDTO address3 = AddressDTO.builder()
                .street("Warehouse Road")
                .houseNumber("789")
                .city("Ostrava")
                .postalCode("70200")
                .country("Czech Republic")
                .isPrimary(false)
                .build();

        CustomerDTO customer2DTO = CustomerDTO.builder()
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@business.com")
                .phoneNumber("+420987654321")
                .dateOfBirth(LocalDate.of(1982, 8, 20))
                .isActive(true)
                .customerType(CustomerType.PRIVATE)
                .taxId("CZ12345678")
                .addresses(Set.of(address2, address3))
                .build();

        AddressDTO address4 = AddressDTO.builder()
                .street("Luxury Lane")
                .houseNumber("1")
                .city("Vilnius")
                .postalCode("11000")
                .country("Lithuania")
                .isPrimary(true)
                .build();

        CustomerDTO customer3DTO = CustomerDTO.builder()
                .firstName("Michael")
                .lastName("Johnson")
                .email("michael.johnson@vip.com")
                .phoneNumber("+37067876777")
                .dateOfBirth(LocalDate.of(1996, 3, 10))
                .isActive(true)
                .customerType(CustomerType.INDIVIDUAL)
                .nationalId("987654/3210")
                .addresses(Set.of(address4))
                .build();

        // Create customers
        CustomerDTO savedCustomer1 = customerService.createCustomer(customer1DTO);
        CustomerDTO savedCustomer2 = customerService.createCustomer(customer2DTO);
        CustomerDTO savedCustomer3 = customerService.createCustomer(customer3DTO);

        // Create accounts
        Account account1 = Account.builder()
                .accountNumber("ACC-001-" + System.currentTimeMillis())
                .accountType("CHECKING")
                .balance(new BigDecimal("5000.00"))
                .currency("EUR")
                .status("ACTIVE")
                .build();

        Account account2 = Account.builder()
                .accountNumber("ACC-002-" + System.currentTimeMillis())
                .accountType("SAVINGS")
                .balance(new BigDecimal("15000.00"))
                .currency("EUR")
                .status("ACTIVE")
                .build();

        Account account3 = Account.builder()
                .accountNumber("ACC-003-" + System.currentTimeMillis())
                .accountType("BUSINESS")
                .balance(new BigDecimal("50000.00"))
                .currency("EUR")
                .status("ACTIVE")
                .build();

        Account account4 = Account.builder()
                .accountNumber("ACC-004-" + System.currentTimeMillis())
                .accountType("CHECKING")
                .balance(new BigDecimal("25000.00"))
                .currency("EUR")
                .status("ACTIVE")
                .build();

        Account savedAccount1 = accountRepository.save(account1);
        Account savedAccount2 = accountRepository.save(account2);
        Account savedAccount3 = accountRepository.save(account3);
        Account savedAccount4 = accountRepository.save(account4);

        // Assign customers to accounts
        accountAssignmentService.assignCustomerToAccount(savedCustomer1.getId(), savedAccount1.getId());
        accountAssignmentService.assignCustomerToAccount(savedCustomer1.getId(), savedAccount2.getId());
        accountAssignmentService.assignCustomerToAccount(savedCustomer2.getId(), savedAccount3.getId());
        accountAssignmentService.assignCustomerToAccount(savedCustomer3.getId(), savedAccount4.getId());
        accountAssignmentService.assignCustomerToAccount(savedCustomer2.getId(), savedAccount4.getId()); // Shared account

        log.info("Test data initialized successfully. Created {} customers and {} accounts", 3, 4);
    }

}
