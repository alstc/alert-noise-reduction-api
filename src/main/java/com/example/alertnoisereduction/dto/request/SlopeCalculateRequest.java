package com.example.alertnoisereduction.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class SlopeCalculateRequest {
    
    @NotNull(message = "客户ID不能为空")
    @Positive(message = "客户ID必须为正整数")
    private Integer customerId;
    
    @NotBlank(message = "指标名称不能为空")
    private String metricName;
    
    private Integer days = 7;
}