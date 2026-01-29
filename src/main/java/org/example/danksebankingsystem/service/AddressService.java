package org.example.danksebankingsystem.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.danksebankingsystem.dto.AddressDTO;
import org.example.danksebankingsystem.exception.ResourceNotFoundException;
import org.example.danksebankingsystem.mapper.AddressMapper;
import org.example.danksebankingsystem.model.Address;
import org.example.danksebankingsystem.model.Customer;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AddressService {
    private final AddressMapper addressMapper;
    
    public void updateCustomerAddresses(Customer customerEntity, Set<AddressDTO> addressDTOs){
        Set<Long> requestedIds = getRequestedAddressIds(addressDTOs);
        removeUnrequestedAddresses(customerEntity, requestedIds);
        updateOrCreateAddresses(customerEntity, addressDTOs);
    }

    private Set<Long> getRequestedAddressIds(Set<AddressDTO> addressDTOs) {
        return addressDTOs.stream().map(AddressDTO::getId).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    private void removeUnrequestedAddresses(Customer customerEntity, Set<Long> requestedIds) {
        Set<Address> toRemove = customerEntity.getAddresses().stream()
                .filter(address-> address.getId() != null && !requestedIds.contains(address.getId()))
                .collect(Collectors.toSet());
        
        toRemove.forEach(address ->{
            customerEntity.removeAddress(address);
        });
    }
    private void updateOrCreateAddresses(Customer customerEntity, Set<AddressDTO> addressDTOs) {
        addressDTOs.forEach(addressDTO -> {
            if (addressDTO.getId()!=null){
                updateExistingAddress(customerEntity, addressDTO);
            } else{
                createNewAddress(customerEntity, addressDTO);
            }
        });
    }

    private void updateExistingAddress(Customer customerEntity, AddressDTO addressDTO) {
        Address existingAddress = customerEntity.getAddresses().stream()
                .filter(addr -> addressDTO.getId().equals(addr.getId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Address with ID " + addressDTO.getId() +
                                " not found for customer " + customerEntity.getId()
                ));

        log.debug("Updating existing address ID: {}", addressDTO.getId());
        addressMapper.updateEntity(addressDTO, existingAddress);
    }

    private void createNewAddress(Customer customerEntity, AddressDTO addressDTO) {
        Address newAddress = addressMapper.toEntity(addressDTO);
        customerEntity.addAddress(newAddress);
    }
}
