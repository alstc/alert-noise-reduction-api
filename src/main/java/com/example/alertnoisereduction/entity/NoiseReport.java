package com.example.alertnoisereduction.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "noise_reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoiseReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "report_date", nullable = false)
    private LocalDate reportDate;

    @Column(name = "customer_id")
    private Integer customerId;

    @Column(name = "total_triggers")
    private Integer totalTriggers = 0;

    @Column(name = "duplicate_count")
    private Integer duplicateCount = 0;

    @Column(name = "suppressed_count")
    private Integer suppressedCount = 0;

    @Column(name = "final_alerts")
    private Integer finalAlerts = 0;

    @Column(name = "suppression_rate")
    private Double suppressionRate = 0.0;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}