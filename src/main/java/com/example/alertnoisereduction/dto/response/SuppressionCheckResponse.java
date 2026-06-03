package com.example.alertnoisereduction.dto.response;

import lombok.Data;

@Data
public class SuppressionCheckResponse {
    
    private Boolean wouldTrigger;
    private Boolean wouldSuppress;
    private String suppressionReason;
    private SuppressWindowResponse windowInfo;
    private Double metricValue;
    private Double threshold;
    private Double deviationPercentage;
    private String simulationTime;
}