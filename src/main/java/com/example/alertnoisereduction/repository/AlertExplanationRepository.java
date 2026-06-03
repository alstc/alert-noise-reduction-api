package com.example.alertnoisereduction.repository;

import com.example.alertnoisereduction.entity.AlertExplanation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AlertExplanationRepository extends JpaRepository<AlertExplanation, Integer> {
    
    Optional<AlertExplanation> findByAlertEventId(Integer alertEventId);
}