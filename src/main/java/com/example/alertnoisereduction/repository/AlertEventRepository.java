package com.example.alertnoisereduction.repository;

import com.example.alertnoisereduction.entity.AlertEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AlertEventRepository extends JpaRepository<AlertEvent, Integer> {
    
    List<AlertEvent> findByCustomerId(Integer customerId);
    
    List<AlertEvent> findByStatus(String status);
    
    List<AlertEvent> findByCustomerIdAndRuleId(Integer customerId, Integer ruleId);
    
    List<AlertEvent> findByCustomerIdAndRuleIdAndOccurredAtBetween(
            Integer customerId, Integer ruleId, LocalDateTime startTime, LocalDateTime endTime);
    
    List<AlertEvent> findByOccurredAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    List<AlertEvent> findByIsShadowTrue();
    
    List<AlertEvent> findByIsShadowTrueAndCustomerId(Integer customerId);
    
    @Query("SELECT e FROM AlertEvent e WHERE e.priorityScore >= :minPriority AND e.status IN :statuses")
    List<AlertEvent> findByPriorityScoreGreaterThanEqualAndStatusIn(
            @Param("minPriority") Double minPriority, 
            @Param("statuses") List<String> statuses);
}