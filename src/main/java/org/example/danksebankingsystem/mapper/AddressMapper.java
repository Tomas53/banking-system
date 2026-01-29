package org.example.danksebankingsystem.mapper;

import org.example.danksebankingsystem.dto.AddressDTO;
import org.example.danksebankingsystem.model.Address;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
public class AddressMapper {

    public Address toEntity(AddressDTO addressDTO) {
        if (addressDTO == null) {
            return null;
        }
        return Address.builder()
                .id(addressDTO.getId())
                .street(addressDTO.getStreet())
                .houseNumber(addressDTO.getHouseNumber())
                .apartmentNumber(addressDTO.getApartmentNumber())
                .city(addressDTO.getCity())
                .postalCode(addressDTO.getPostalCode())
                .country(addressDTO.getCountry())
                .isPrimary(addressDTO.getIsPrimary() != null ? addressDTO.getIsPrimary() : false)
                .build();
    }

    public AddressDTO toDTO(Address addressEntity) {
        return AddressDTO.builder()
                .id(addressEntity.getId())
                .street(addressEntity.getStreet())
                .houseNumber(addressEntity.getHouseNumber())
                .apartmentNumber(addressEntity.getApartmentNumber())
                .city(addressEntity.getCity())
                .postalCode(addressEntity.getPostalCode())
                .country(addressEntity.getCountry())
                .isPrimary(addressEntity.getIsPrimary())
                .build();
    }

    public void updateEntity(AddressDTO addressDTO, Address addressEntity) {
        if (addressDTO == null || addressEntity == null) {
            return;
        }
        Optional.ofNullable(addressDTO.getStreet()).ifPresent(street -> addressEntity.setStreet(street));
        Optional.ofNullable(addressDTO.getHouseNumber()).ifPresent(houseNumber -> addressEntity.setHouseNumber(houseNumber));
        Optional.ofNullable(addressDTO.getApartmentNumber()).ifPresent(apartmentNumber -> addressEntity.setApartmentNumber(apartmentNumber));
        Optional.ofNullable(addressDTO.getCity()).ifPresent(city -> addressEntity.setCity(city));
        Optional.ofNullable(addressDTO.getPostalCode()).ifPresent(postalCode -> addressEntity.setPostalCode(postalCode));
        Optional.ofNullable(addressDTO.getCountry()).ifPresent(country -> addressEntity.setCountry(country));
        Optional.ofNullable(addressDTO.getIsPrimary()).ifPresent(isPrimary -> addressEntity.setIsPrimary(isPrimary));
    }
}
