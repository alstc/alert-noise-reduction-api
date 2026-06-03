package com.example.alertnoisereduction.dto.response;

import com.example.alertnoisereduction.entity.AlertRule;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AlertRuleResponse {
    
    private Integer id;
    private String name;
    private String metricName;
    private Double thresholdValue;
    private String thresholdType;
    private Integer windowHours;
    private Double priorityWeight;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static AlertRuleResponse fromEntity(AlertRule rule) {
        AlertRuleResponse response = new AlertRuleResponse();
        response.setId(rule.getId());
        response.setName(rule.getName());
        response.setMetricName(rule.getMetricName());
        response.setThresholdValue(rule.getThresholdValue());
        response.setThresholdType(rule.getThresholdType());
        response.setWindowHours(rule.getWindowHours());
        response.setPriorityWeight(rule.getPriorityWeight());
        response.setIsActive(rule.getIsActive());
        response.setCreatedAt(rule.getCreatedAt());
        response.setUpdatedAt(rule.getUpdatedAt());
        return response;
    }
}