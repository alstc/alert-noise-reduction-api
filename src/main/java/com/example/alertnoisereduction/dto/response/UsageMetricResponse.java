package com.example.alertnoisereduction.dto.response;

import com.example.alertnoisereduction.entity.UsageMetric;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class UsageMetricResponse {
    
    private Integer id;
    private Integer customerId;
    private String metricName;
    private LocalDate metricDate;
    private Double metricValue;
    private LocalDateTime createdAt;
    
    public static UsageMetricResponse fromEntity(UsageMetric metric) {
        UsageMetricResponse response = new UsageMetricResponse();
        response.setId(metric.getId());
        response.setCustomerId(metric.getCustomer().getId());
        response.setMetricName(metric.getMetricName());
        response.setMetricDate(metric.getMetricDate());
        response.setMetricValue(metric.getMetricValue());
        response.setCreatedAt(metric.getCreatedAt());
        return response;
    }
}