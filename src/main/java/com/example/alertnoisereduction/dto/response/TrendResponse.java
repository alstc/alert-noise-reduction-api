package com.example.alertnoisereduction.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class TrendResponse {
    
    private String trend;
    private Double slope;
    private List<Double> values;
    private Double average;
    private Double latest;
}