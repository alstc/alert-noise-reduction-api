package com.example.alertnoisereduction.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class SuppressionInfoResponse {
    
    private Integer eventId;
    private Integer customerId;
    private Integer ruleId;
    private Boolean isSuppressed;
    private List<SuppressWindowResponse> activeWindows;
}