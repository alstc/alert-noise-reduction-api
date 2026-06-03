package com.example.alertnoisereduction.dto.response;

import com.example.alertnoisereduction.entity.SuppressWindow;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SuppressWindowResponse {
    
    private Integer id;
    private Integer ruleId;
    private Integer durationHours;
    private String strategy;
    private Boolean isActive;
    private LocalDateTime createdAt;
    
    public static SuppressWindowResponse fromEntity(SuppressWindow window) {
        SuppressWindowResponse response = new SuppressWindowResponse();
        response.setId(window.getId());
        response.setRuleId(window.getAlertRule().getId());
        response.setDurationHours(window.getDurationHours());
        response.setStrategy(window.getStrategy());
        response.setIsActive(window.getIsActive());
        response.setCreatedAt(window.getCreatedAt());
        return response;
    }
}