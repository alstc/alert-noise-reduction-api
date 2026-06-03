package com.example.alertnoisereduction.repository;

import com.example.alertnoisereduction.entity.AlertRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRuleRepository extends JpaRepository<AlertRule, Integer> {
    
    List<AlertRule> findByMetricName(String metricName);
    
    List<AlertRule> findByIsActiveTrue();
    
    List<AlertRule> findByName(String name);
}