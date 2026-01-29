package org.example.danksebankingsystem.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.danksebankingsystem.enums.CustomerType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDTO {

    private Long id;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Phone number is required")
    private String phoneNumber;

    private LocalDate dateOfBirth;

    private Boolean isActive;

    @NotNull(message = "Customer type is required")
    private CustomerType customerType;

    private String nationalId;

    private String taxId;

    @NotEmpty(message = "At least one address is required")
    @Valid
    private Set<AddressDTO> addresses;

    // Response-only fields
    private Integer age;
    private Integer numberOfAccounts;
    private LocalDateTime creationDate;
    private LocalDateTime lastModifiedDate;
}
