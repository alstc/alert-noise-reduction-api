package com.example.alertnoisereduction.dto.request;

import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class AlertRuleUpdateRequest {
    
    private String name;
    
    private String metricName;
    
    private Double thresholdValue;
    
    private String thresholdType;
    
    @Positive(message = "窗口时间必须为正整数")
    private Integer windowHours;
    
    private Double priorityWeight;
    
    private Boolean isActive;
}