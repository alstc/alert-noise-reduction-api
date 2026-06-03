package com.example.alertnoisereduction.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CustomerCreateRequest {
    
    @NotBlank(message = "客户名称不能为空")
    @Size(max = 200, message = "客户名称长度不能超过200")
    private String name;
    
    @NotBlank(message = "客户等级不能为空")
    @Size(max = 50, message = "客户等级长度不能超过50")
    private String level;
    
    @NotBlank(message = "负责人不能为空")
    @Size(max = 100, message = "负责人长度不能超过100")
    private String owner;
    
    private Boolean isKeyCustomer = false;
}