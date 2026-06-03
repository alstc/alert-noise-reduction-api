package com.example.alertnoisereduction.dto.response;

import lombok.Data;

import java.util.Map;

@Data
public class StatisticsSummaryResponse {
    
    private Integer totalTriggers;
    private Integer totalDuplicates;
    private Integer totalSuppressed;
    private Integer totalFinalAlerts;
    private Double overallSuppressionRate;
    private Integer reportCount;
    private Map<String, String> dateRange;
}