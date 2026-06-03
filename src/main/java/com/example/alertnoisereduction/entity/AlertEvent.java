package com.example.alertnoisereduction.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "alert_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private AlertRule alertRule;

    @Column(name = "status", length = 50, nullable = false)
    private String status;

    @Column(name = "priority_score")
    private Double priorityScore;

    @Column(name = "triggered_value")
    private Double triggeredValue;

    @Column(name = "is_suppressed")
    private Boolean isSuppressed = false;

    @Column(name = "is_shadow")
    private Boolean isShadow = false;

    @Column(name = "occurred_at")
    private LocalDateTime occurredAt = LocalDateTime.now();

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @OneToOne(mappedBy = "alertEvent", cascade = CascadeType.ALL, orphanRemoval = true)
    private AlertExplanation explanation;
}