package com.example.alertnoisereduction.service;

import com.example.alertnoisereduction.dto.request.CustomerCreateRequest;
import com.example.alertnoisereduction.dto.request.CustomerUpdateRequest;
import com.example.alertnoisereduction.dto.response.CustomerResponse;
import com.example.alertnoisereduction.entity.Customer;
import com.example.alertnoisereduction.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional
    public CustomerResponse createCustomer(CustomerCreateRequest request) {
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setLevel(request.getLevel());
        customer.setOwner(request.getOwner());
        customer.setIsKeyCustomer(request.getIsKeyCustomer() != null ? request.getIsKeyCustomer() : false);
        
        Customer savedCustomer = customerRepository.save(customer);
        return CustomerResponse.fromEntity(savedCustomer);
    }

    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(CustomerResponse::fromEntity)
                .toList();
    }

    public CustomerResponse getCustomerById(Integer id) {
        return customerRepository.findById(id)
                .map(CustomerResponse::fromEntity)
                .orElse(null);
    }

    @Transactional
    public CustomerResponse updateCustomer(Integer id, CustomerUpdateRequest request) {
        Optional<Customer> customerOpt = customerRepository.findById(id);
        if (customerOpt.isEmpty()) {
            return null;
        }

        Customer customer = customerOpt.get();
        if (request.getName() != null) customer.setName(request.getName());
        if (request.getLevel() != null) customer.setLevel(request.getLevel());
        if (request.getOwner() != null) customer.setOwner(request.getOwner());
        if (request.getIsKeyCustomer() != null) customer.setIsKeyCustomer(request.getIsKeyCustomer());

        Customer updatedCustomer = customerRepository.save(customer);
        return CustomerResponse.fromEntity(updatedCustomer);
    }

    @Transactional
    public boolean deleteCustomer(Integer id) {
        if (!customerRepository.existsById(id)) {
            return false;
        }
        customerRepository.deleteById(id);
        return true;
    }

    public List<CustomerResponse> getKeyCustomers() {
        return customerRepository.findByIsKeyCustomerTrue().stream()
                .map(CustomerResponse::fromEntity)
                .toList();
    }
}