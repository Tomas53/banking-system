package org.example.danksebankingsystem.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.danksebankingsystem.dto.CustomerDTO;
import org.example.danksebankingsystem.dto.CustomerSearchResponseDTO;
import org.example.danksebankingsystem.exception.DuplicateResourceException;
import org.example.danksebankingsystem.exception.ResourceNotFoundException;
import org.example.danksebankingsystem.mapper.CustomerMapper;
import org.example.danksebankingsystem.model.Customer;
import org.example.danksebankingsystem.repository.CustomerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;
    private final AddressService addressService;

    @Transactional
    public CustomerDTO createCustomer(CustomerDTO customerDTO) {
        validateUniqueCustomer(customerDTO);

        Customer customerEntity = customerMapper.toCustomer(customerDTO);
        Customer savedCustomer = customerRepository.save(customerEntity);

        return customerMapper.toDTO(savedCustomer);
    }

    @Transactional
    public CustomerDTO updateCustomer(Long id, CustomerDTO customerDTO) {
        log.info("Updating customer with ID: {}", id);

        Customer existingCustomer = customerRepository.findByIdWithAddresses(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        // Update basic fields
        customerMapper.updateEntity(customerDTO, existingCustomer);

        if (customerDTO.getAddresses() != null) {
            addressService.updateCustomerAddresses(existingCustomer, customerDTO.getAddresses());
        }

        Customer updatedCustomer = customerRepository.save(existingCustomer);
        log.info("Customer {} successfully updated", id);

        return customerMapper.toDTO(updatedCustomer);
    }

    @Transactional
    public CustomerSearchResponseDTO searchCustomers(String searchTerm, int page, int size) {
        log.info("Searching customers with term: '{}', page: {}, size: {}", searchTerm, page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Customer> customerPage = customerRepository.searchCustomers(searchTerm, pageable);

        List<CustomerDTO> customers = customerPage.getContent().stream()
                .map(customerMapper::toDTO)
                .collect(Collectors.toList());

        return CustomerSearchResponseDTO.builder()
                .customers(customers)
                .totalElements(customerPage.getTotalElements())
                .totalPages(customerPage.getTotalPages())
                .currentPage(customerPage.getNumber())
                .pageSize(customerPage.getSize())
                .build();
    }

    @Transactional
    public CustomerDTO getCustomerById(Long id) {
        log.info("Getting customer with ID: {}", id);
        Customer customer = customerRepository.findByIdWithAddresses(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        return customerMapper.toDTO(customer);
    }

    private void validateUniqueCustomer(CustomerDTO customerDTO) {
        boolean exists = customerRepository.existsByFirstNameAndLastNameAndEmailAndPhoneNumber(
                customerDTO.getFirstName(),
                customerDTO.getLastName(),
                customerDTO.getEmail(),
                customerDTO.getPhoneNumber()
        );

        if (exists) {
            throw new DuplicateResourceException(
                    "Customer with same name, lastname, email and phone number already exists");
        }
    }

}
