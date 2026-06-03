package com.example.alertnoisereduction.dto.response;

import com.example.alertnoisereduction.entity.AlertEvent;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AlertEventResponse {
    
    private Integer id;
    private Integer customerId;
    private Integer ruleId;
    private String status;
    private Double priorityScore;
    private Double triggeredValue;
    private Double thresholdValue;
    private Boolean isSuppressed;
    private Boolean isShadow;
    private LocalDateTime occurredAt;
    private LocalDateTime resolvedAt;
    
    public static AlertEventResponse fromEntity(AlertEvent event) {
        AlertEventResponse response = new AlertEventResponse();
        response.setId(event.getId());
        response.setCustomerId(event.getCustomer().getId());
        response.setRuleId(event.getAlertRule().getId());
        response.setStatus(event.getStatus());
        response.setPriorityScore(event.getPriorityScore());
        response.setTriggeredValue(event.getTriggeredValue());
        response.setThresholdValue(event.getAlertRule().getThresholdValue());
        response.setIsSuppressed(event.getIsSuppressed());
        response.setIsShadow(event.getIsShadow());
        response.setOccurredAt(event.getOccurredAt());
        response.setResolvedAt(event.getResolvedAt());
        return response;
    }
}