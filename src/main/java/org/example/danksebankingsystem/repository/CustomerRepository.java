package org.example.danksebankingsystem.repository;

import org.example.danksebankingsystem.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByFirstNameAndLastNameAndEmailAndPhoneNumber(
            String firstName, String lastName, String email, String phoneNumber);


    @Query("""
    SELECT DISTINCT c 
    FROM Customer c 
    LEFT JOIN FETCH c.addresses a
    WHERE LOWER(c.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
       OR LOWER(c.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
       OR LOWER(a.city) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
       OR LOWER(a.street) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
    """)
    Page<Customer> searchCustomers(@Param("searchTerm") String searchTerm, Pageable pageable);

    @Query("SELECT c FROM Customer c LEFT JOIN FETCH c.addresses WHERE c.id = :id")
    Optional<Customer> findByIdWithAddresses(@Param("id") Long id);

}
