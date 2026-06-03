package com.example.alertnoisereduction.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class AlertRuleCreateRequest {
    
    @NotBlank(message = "规则名称不能为空")
    private String name;
    
    @NotBlank(message = "指标名称不能为空")
    private String metricName;
    
    @NotNull(message = "阈值不能为空")
    private Double thresholdValue;
    
    @NotBlank(message = "阈值类型不能为空")
    private String thresholdType;
    
    @NotNull(message = "窗口时间不能为空")
    @Positive(message = "窗口时间必须为正整数")
    private Integer windowHours;
    
    private Double priorityWeight = 1.0;
}