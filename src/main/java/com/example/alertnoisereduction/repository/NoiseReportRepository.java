package com.example.alertnoisereduction.repository;

import com.example.alertnoisereduction.entity.NoiseReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface NoiseReportRepository extends JpaRepository<NoiseReport, Integer> {
    
    Optional<NoiseReport> findByReportDate(LocalDate reportDate);
    
    List<NoiseReport> findByReportDateBetween(LocalDate startDate, LocalDate endDate);
    
    List<NoiseReport> findByCustomerId(Integer customerId);
}