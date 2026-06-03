package com.example.alertnoisereduction.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class SuppressWindowCreateRequest {
    
    @NotNull(message = "规则ID不能为空")
    @Positive(message = "规则ID必须为正整数")
    private Integer ruleId;
    
    @NotNull(message = "时长不能为空")
    @Positive(message = "时长必须为正整数")
    private Integer durationHours;
    
    @NotBlank(message = "策略不能为空")
    private String strategy;
    
    private Boolean isActive = true;
}