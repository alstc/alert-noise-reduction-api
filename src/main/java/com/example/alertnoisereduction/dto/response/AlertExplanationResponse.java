package com.example.alertnoisereduction.dto.response;

import com.example.alertnoisereduction.entity.AlertExplanation;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AlertExplanationResponse {
    
    private Integer id;
    private Integer alertEventId;
    private Double hitValue;
    private Double thresholdValue;
    private Double deviationPercentage;
    private String reason;
    private String calculationDetail;
    private LocalDateTime createdAt;
    
    public static AlertExplanationResponse fromEntity(AlertExplanation explanation) {
        AlertExplanationResponse response = new AlertExplanationResponse();
        response.setId(explanation.getId());
        response.setAlertEventId(explanation.getAlertEvent().getId());
        response.setHitValue(explanation.getHitValue());
        response.setThresholdValue(explanation.getThresholdValue());
        response.setDeviationPercentage(explanation.getDeviationPercentage());
        response.setReason(explanation.getReason());
        response.setCalculationDetail(explanation.getCalculationDetail());
        response.setCreatedAt(explanation.getCreatedAt());
        return response;
    }
}