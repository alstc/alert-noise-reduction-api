package com.example.alertnoisereduction.dto.response;

import lombok.Data;

import java.util.Map;

@Data
public class NoiseReductionRateResponse {
    
    private Map<String, Object> currentPeriod;
    private Map<String, Object> previousPeriod;
    private Double rateChange;
    private Boolean improvement;
}