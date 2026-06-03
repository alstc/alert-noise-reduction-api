package com.example.alertnoisereduction.dto.response;

import com.example.alertnoisereduction.entity.NoiseReport;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class NoiseReportResponse {
    
    private Integer id;
    private LocalDate reportDate;
    private Integer customerId;
    private Integer totalTriggers;
    private Integer duplicateCount;
    private Integer suppressedCount;
    private Integer finalAlerts;
    private Double suppressionRate;
    private LocalDateTime createdAt;
    
    public static NoiseReportResponse fromEntity(NoiseReport report) {
        NoiseReportResponse response = new NoiseReportResponse();
        response.setId(report.getId());
        response.setReportDate(report.getReportDate());
        response.setCustomerId(report.getCustomerId());
        response.setTotalTriggers(report.getTotalTriggers());
        response.setDuplicateCount(report.getDuplicateCount());
        response.setSuppressedCount(report.getSuppressedCount());
        response.setFinalAlerts(report.getFinalAlerts());
        response.setSuppressionRate(report.getSuppressionRate());
        response.setCreatedAt(report.getCreatedAt());
        return response;
    }
}