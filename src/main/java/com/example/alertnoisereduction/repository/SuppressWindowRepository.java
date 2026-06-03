package com.example.alertnoisereduction.repository;

import com.example.alertnoisereduction.entity.SuppressWindow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SuppressWindowRepository extends JpaRepository<SuppressWindow, Integer> {
    
    List<SuppressWindow> findByRuleId(Integer ruleId);
    
    List<SuppressWindow> findByRuleIdAndIsActiveTrue(Integer ruleId);
}