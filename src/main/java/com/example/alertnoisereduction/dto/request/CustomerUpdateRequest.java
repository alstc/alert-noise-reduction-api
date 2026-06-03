package com.example.alertnoisereduction.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CustomerUpdateRequest {
    
    @Size(max = 200, message = "客户名称长度不能超过200")
    private String name;
    
    @Size(max = 50, message = "客户等级长度不能超过50")
    private String level;
    
    @Size(max = 100, message = "负责人长度不能超过100")
    private String owner;
    
    private Boolean isKeyCustomer;
}