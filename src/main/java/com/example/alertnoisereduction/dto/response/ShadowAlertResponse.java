package com.example.alertnoisereduction.dto.response;

import lombok.Data;

@Data
public class ShadowAlertResponse {
    
    private Boolean success;
    private Integer shadowEventId;
    private Integer customerId;
    private String customerName;
    private Double originalPriority;
    private Double escalatedPriority;
    private String escalationType;
    private String reason;
}