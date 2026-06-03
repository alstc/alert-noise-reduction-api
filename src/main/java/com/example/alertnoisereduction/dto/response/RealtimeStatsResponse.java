package com.example.alertnoisereduction.dto.response;

import lombok.Data;

@Data
public class RealtimeStatsResponse {
    
    private String timestamp;
    private String date;
    private Integer totalEventsToday;
    private Integer suppressedEventsToday;
    private Integer firingEventsToday;
    private Integer shadowEventsToday;
    private Integer activeAlerts;
    private Double suppressionRateToday;
}