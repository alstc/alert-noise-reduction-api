package com.example.alertnoisereduction.dto.response;

import com.example.alertnoisereduction.entity.Customer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CustomerResponse {
    
    private Integer id;
    private String name;
    private String level;
    private String owner;
    private Boolean isKeyCustomer;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static CustomerResponse fromEntity(Customer customer) {
        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());
        response.setLevel(customer.getLevel());
        response.setOwner(customer.getOwner());
        response.setIsKeyCustomer(customer.getIsKeyCustomer());
        response.setCreatedAt(customer.getCreatedAt());
        response.setUpdatedAt(customer.getUpdatedAt());
        return response;
    }
}