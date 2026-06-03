package com.example.alertnoisereduction.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "suppress_windows")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SuppressWindow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private AlertRule alertRule;

    @Column(name = "duration_hours", nullable = false)
    private Integer durationHours;

    @Column(name = "strategy", length = 50, nullable = false)
    private String strategy;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}