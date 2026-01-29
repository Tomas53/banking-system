package org.example.danksebankingsystem.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.danksebankingsystem.dto.CustomerDTO;
import org.example.danksebankingsystem.exception.DuplicateResourceException;
import org.example.danksebankingsystem.exception.ResourceNotFoundException;
import org.example.danksebankingsystem.mapper.CustomerMapper;
import org.example.danksebankingsystem.model.Account;
import org.example.danksebankingsystem.model.Customer;
import org.example.danksebankingsystem.repository.AccountRepository;
import org.example.danksebankingsystem.repository.CustomerRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountAssignmentService {
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final CustomerMapper customerMapper;

    @Transactional
    public CustomerDTO assignCustomerToAccount(Long customerId, Long accountId) {

        Customer customerEntity = findCustomer(customerId);
        Account accountEntity = findAccount(accountId);

        validateNotAlreadyAssigned(customerEntity, accountEntity);

        accountEntity.addCustomer(customerEntity);
        accountRepository.save(accountEntity);

        return customerMapper.toDTO(customerEntity);
    }

    private Customer findCustomer(Long customerId) {
        return customerRepository.findById(customerId)
               .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));
    }

    private Account findAccount(Long accountId) {
        return accountRepository.findByIdWithCustomers(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
    }

    private void validateNotAlreadyAssigned(Customer customerEntity, Account account) {
        boolean alreadyAssigned = account.getCustomers().stream()
                .anyMatch(customer -> isSameCustomer(customer, customerEntity));

        if (alreadyAssigned) {
            throw new DuplicateResourceException("Customer is already assigned to this account");
        }
    }
    private boolean isSameCustomer(Customer customer1, Customer customer2) {
        return customer1.getFirstName().equals(customer2.getFirstName()) &&
                customer1.getLastName().equals(customer2.getLastName()) &&
                customer1.getEmail().equals(customer2.getEmail()) &&
                customer1.getPhoneNumber().equals(customer2.getPhoneNumber());
    }

}
