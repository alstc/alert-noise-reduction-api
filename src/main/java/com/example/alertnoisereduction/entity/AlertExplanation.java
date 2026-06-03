package com.example.alertnoisereduction.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "alert_explanations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertExplanation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alert_event_id", nullable = false, unique = true)
    private AlertEvent alertEvent;

    @Column(name = "hit_value", nullable = false)
    private Double hitValue;

    @Column(name = "threshold_value", nullable = false)
    private Double thresholdValue;

    @Column(name = "deviation_percentage", nullable = false)
    private Double deviationPercentage;

    @Column(name = "reason", columnDefinition = "TEXT", nullable = false)
    private String reason;

    @Column(name = "calculation_detail", columnDefinition = "TEXT", nullable = false)
    private String calculationDetail;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}