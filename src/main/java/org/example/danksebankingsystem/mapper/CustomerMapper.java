package org.example.danksebankingsystem.mapper;

import lombok.RequiredArgsConstructor;
import org.example.danksebankingsystem.dto.AddressDTO;
import org.example.danksebankingsystem.dto.CustomerDTO;
import org.example.danksebankingsystem.model.Address;
import org.example.danksebankingsystem.model.Customer;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CustomerMapper {
    private final AddressMapper addressMapper;

    public Customer toCustomer(CustomerDTO customerDTO) {
        if (customerDTO == null) {
            return null;
        }

        Customer customer = Customer.builder()
                .firstName(customerDTO.getFirstName())
                .lastName(customerDTO.getLastName())
                .email(customerDTO.getEmail())
                .phoneNumber(customerDTO.getPhoneNumber())
                .dateOfBirth(customerDTO.getDateOfBirth())
                .dateOfBirth(customerDTO.getDateOfBirth())
                .isActive(customerDTO.getIsActive() != null ? customerDTO.getIsActive() : true)
                .customerType(customerDTO.getCustomerType())
                .nationalId(customerDTO.getNationalId())
                .taxId(customerDTO.getTaxId())
                .addresses(new HashSet<>())
                .accounts(new HashSet<>())
                .build();

        if (customerDTO.getAddresses() != null) {
            Set<Address> addresses = customerDTO.getAddresses().stream()
                    .map(addressDTO -> addressMapper.toEntity(addressDTO))
                    .collect(Collectors.toSet());

            addresses.forEach(addressEntity -> customer.addAddress(addressEntity));
        }
        return customer;
    }

    public CustomerDTO toDTO(Customer customerEntity) {
        if (customerEntity == null) {
            return null;
        }

        Set<AddressDTO> addressDTOs = customerEntity.getAddresses() != null
                ? customerEntity.getAddresses().stream()
                .map(addressDTO -> addressMapper.toDTO(addressDTO))
                .collect(Collectors.toSet())
                : new HashSet<>();

        int numberOfAccounts = customerEntity.getAccounts() != null
                ? customerEntity.getAccounts().size()
                : 0;

        return CustomerDTO.builder()
                .id(customerEntity.getId())
                .firstName(customerEntity.getFirstName())
                .lastName(customerEntity.getLastName())
                .email(customerEntity.getEmail())
                .phoneNumber(customerEntity.getPhoneNumber())
                .dateOfBirth(customerEntity.getDateOfBirth())
                .age(customerEntity.getAge())
                .isActive(customerEntity.getIsActive())
                .customerType(customerEntity.getCustomerType())
                .nationalId(customerEntity.getNationalId())
                .taxId(customerEntity.getTaxId())
                .addresses(addressDTOs)
                .numberOfAccounts(numberOfAccounts)
                .creationDate(customerEntity.getCreationDate())
                .lastModifiedDate(customerEntity.getLastModifiedDate())
                .build();
    }

    public void updateEntity(CustomerDTO customerDTO, Customer customerEntity) {
        if (customerDTO == null || customerEntity == null) {
            return;
        }

        Optional.ofNullable(customerDTO.getFirstName()).ifPresent(firstName -> customerEntity.setFirstName(firstName));
        Optional.ofNullable(customerDTO.getLastName()).ifPresent(lastName -> customerEntity.setLastName(lastName));
        Optional.ofNullable(customerDTO.getEmail()).ifPresent(email -> customerEntity.setEmail(email));
        Optional.ofNullable(customerDTO.getPhoneNumber()).ifPresent(phoneNumber -> customerEntity.setPhoneNumber(phoneNumber));
        Optional.ofNullable(customerDTO.getDateOfBirth()).ifPresent(dateOfBirth -> customerEntity.setDateOfBirth(dateOfBirth));
        Optional.ofNullable(customerDTO.getIsActive()).ifPresent(isActive -> customerEntity.setIsActive(isActive));
        Optional.ofNullable(customerDTO.getCustomerType()).ifPresent(customerType -> customerEntity.setCustomerType(customerType));
        Optional.ofNullable(customerDTO.getNationalId()).ifPresent(nationalId -> customerEntity.setNationalId(nationalId));
        Optional.ofNullable(customerDTO.getTaxId()).ifPresent(taxId -> customerEntity.setTaxId(taxId));
    }

}
