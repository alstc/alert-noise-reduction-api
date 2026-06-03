package com.example.alertnoisereduction.dto.response;

import lombok.Data;

@Data
public class PriorityResponse {
    
    private Double priorityScore;
    private Double baseWeight;
    private Double levelMultiplier;
    private Double deviationMultiplier;
    private Double durationMultiplier;
    private String customerLevel;
    private Double triggeredValue;
    private Double deviationPercentage;
    private Integer durationDays;
    private String calculationDetail;
}