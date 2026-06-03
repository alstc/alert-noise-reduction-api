package com.example.alertnoisereduction.repository;

import com.example.alertnoisereduction.entity.UsageMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface UsageMetricRepository extends JpaRepository<UsageMetric, Integer> {
    
    List<UsageMetric> findByCustomerIdOrderByMetricDateAsc(Integer customerId);
    
    List<UsageMetric> findByCustomerIdAndMetricNameOrderByMetricDateAsc(Integer customerId, String metricName);
    
    List<UsageMetric> findByCustomerIdAndMetricNameAndMetricDateBetweenOrderByMetricDateAsc(
            Integer customerId, String metricName, LocalDate startDate, LocalDate endDate);
}