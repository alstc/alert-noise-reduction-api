package com.example.alertnoisereduction.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class PriorityCalculateRequest {
    
    @NotNull(message = "客户ID不能为空")
    @Positive(message = "客户ID必须为正整数")
    private Integer customerId;
    
    @NotNull(message = "规则ID不能为空")
    @Positive(message = "规则ID必须为正整数")
    private Integer ruleId;
    
    private Double triggeredValue;
    
    private Double deviationPercentage;
    
    private Integer durationDays = 1;
}