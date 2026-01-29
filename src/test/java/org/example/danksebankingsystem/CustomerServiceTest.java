package org.example.danksebankingsystem;

import org.example.danksebankingsystem.dto.AddressDTO;
import org.example.danksebankingsystem.dto.CustomerDTO;
import org.example.danksebankingsystem.dto.CustomerSearchResponseDTO;
import org.example.danksebankingsystem.enums.CustomerType;
import org.example.danksebankingsystem.exception.ResourceNotFoundException;
import org.example.danksebankingsystem.mapper.CustomerMapper;
import org.example.danksebankingsystem.model.Customer;
import org.example.danksebankingsystem.repository.CustomerRepository;
import org.example.danksebankingsystem.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerService customerService;

    private CustomerDTO testCustomerDTO;
    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        AddressDTO addressDTO = AddressDTO.builder()
                .street("Test Street")
                .houseNumber("123")
                .city("Vilnius")
                .country("Lithuania")
                .isPrimary(true)
                .build();

        testCustomerDTO = CustomerDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .phoneNumber("+440123456789")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .customerType(CustomerType.INDIVIDUAL)
                .addresses(Set.of(addressDTO))
                .build();

        testCustomer = Customer.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .phoneNumber("+420123456789")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .customerType(CustomerType.INDIVIDUAL)
                .addresses(new HashSet<>())
                .accounts(new HashSet<>())
                .build();
    }

    @Test
    void createCustomer_Success() {
        // Given: Customer doesn't exist yet
        when(customerRepository.existsByFirstNameAndLastNameAndEmailAndPhoneNumber(
                anyString(), anyString(), anyString(), anyString())).thenReturn(false);
        when(customerMapper.toCustomer(testCustomerDTO)).thenReturn(testCustomer);
        when(customerRepository.save(testCustomer)).thenReturn(testCustomer);
        when(customerMapper.toDTO(testCustomer)).thenReturn(testCustomerDTO);

        // When: Create customer
        CustomerDTO result = customerService.createCustomer(testCustomerDTO);

        // Then: Customer is created
        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        assertEquals("Doe", result.getLastName());
        verify(customerRepository, times(1)).save(testCustomer);
    }

    @Test
    void getCustomerById_Success() {
        // Given: Customer exists
        when(customerRepository.findByIdWithAddresses(1L)).thenReturn(Optional.of(testCustomer));
        when(customerMapper.toDTO(testCustomer)).thenReturn(testCustomerDTO);

        // When: Get customer by ID
        CustomerDTO result = customerService.getCustomerById(1L);

        // Then: Customer is returned
        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        verify(customerRepository, times(1)).findByIdWithAddresses(1L);
    }

    @Test
    void getCustomerById_ThrowsException_WhenNotFound() {
        // Given: Customer doesn't exist
        when(customerRepository.findByIdWithAddresses(999L)).thenReturn(Optional.empty());

        // When & Then: Should throw exception
        assertThrows(ResourceNotFoundException.class, () -> {
            customerService.getCustomerById(999L);
        });
    }

    @Test
    void updateCustomer_Success() {
        // Given: Customer exists
        CustomerDTO updateDTO = CustomerDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("newemail@example.com")  // Changed email
                .phoneNumber("+420123456789")
                .customerType(CustomerType.INDIVIDUAL)
                .addresses(Set.of())
                .build();

        when(customerRepository.findByIdWithAddresses(1L)).thenReturn(Optional.of(testCustomer));
        when(customerRepository.save(testCustomer)).thenReturn(testCustomer);
        when(customerMapper.toDTO(testCustomer)).thenReturn(updateDTO);

        // When: Update customer
        CustomerDTO result = customerService.updateCustomer(1L, updateDTO);

        // Then: Customer is updated
        assertNotNull(result);
        assertEquals("newemail@example.com", result.getEmail());
        verify(customerMapper, times(1)).updateEntity(updateDTO, testCustomer);
        verify(customerRepository, times(1)).save(testCustomer);
    }

    @Test
    void searchCustomers_ReturnsResults() {
        // Given: Search returns customers
        Page<Customer> customerPage = new PageImpl<>(List.of(testCustomer));
        when(customerRepository.searchCustomers(anyString(), any(Pageable.class)))
                .thenReturn(customerPage);
        when(customerMapper.toDTO(testCustomer)).thenReturn(testCustomerDTO);

        // When: Search for customers
        CustomerSearchResponseDTO result = customerService.searchCustomers("John", 0, 10);

        // Then: Results are returned
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getCustomers().size());
        assertEquals("John", result.getCustomers().get(0).getFirstName());
    }
}
