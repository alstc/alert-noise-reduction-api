package com.example.alertnoisereduction.repository;

import com.example.alertnoisereduction.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    
    Optional<Customer> findByName(String name);
    
    List<Customer> findByIsKeyCustomerTrue();
    
    List<Customer> findByLevel(String level);
}