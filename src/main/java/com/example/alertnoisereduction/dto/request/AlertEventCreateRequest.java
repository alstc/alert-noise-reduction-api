package com.example.alertnoisereduction.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class AlertEventCreateRequest {
    
    @NotNull(message = "客户ID不能为空")
    @Positive(message = "客户ID必须为正整数")
    private Integer customerId;
    
    @NotNull(message = "规则ID不能为空")
    @Positive(message = "规则ID必须为正整数")
    private Integer ruleId;
    
    @NotBlank(message = "状态不能为空")
    private String status;
    
    private Double priorityScore;
    
    private Double triggeredValue;
    
    private Boolean isSuppressed = false;
    
    private Boolean isShadow = false;
}