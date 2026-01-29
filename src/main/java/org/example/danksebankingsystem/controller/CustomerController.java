package org.example.danksebankingsystem.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.danksebankingsystem.dto.CustomerDTO;
import org.example.danksebankingsystem.dto.CustomerSearchResponseDTO;
import org.example.danksebankingsystem.service.AccountAssignmentService;
import org.example.danksebankingsystem.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;
    private final AccountAssignmentService accountAssignmentService;

    @PostMapping
    public ResponseEntity<CustomerDTO> createCustomer(@Valid @RequestBody CustomerDTO customerDTO) {
        CustomerDTO response = customerService.createCustomer(customerDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Update Customer (with optional assignment)
     */
    @PutMapping("/{id}")
    public ResponseEntity<CustomerDTO> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerDTO customerDTO,
            @RequestParam(required = false) Long assignToAccountId) {

        CustomerDTO response = customerService.updateCustomer(id, customerDTO);

        if (assignToAccountId != null) {
            log.info("Assigning customer {} to account {}", id, assignToAccountId);
            response = accountAssignmentService.assignCustomerToAccount(id, assignToAccountId);  // ← Changed this line
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Get Customers (by ID or search)
     */
    @GetMapping
    public ResponseEntity<?> getCustomers(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (id != null) {
            CustomerDTO customer = customerService.getCustomerById(id);
            return ResponseEntity.ok(customer);
        }

        String term = searchTerm != null ? searchTerm : "";
        CustomerSearchResponseDTO results = customerService.searchCustomers(term, page, size);
        return ResponseEntity.ok(results);
    }
}
