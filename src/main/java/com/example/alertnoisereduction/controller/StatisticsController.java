package com.example.alertnoisereduction.controller;

import com.example.alertnoisereduction.dto.response.ApiResponse;
import com.example.alertnoisereduction.dto.response.NoiseReductionRateResponse;
import com.example.alertnoisereduction.dto.response.NoiseReportResponse;
import com.example.alertnoisereduction.dto.response.RealtimeStatsResponse;
import com.example.alertnoisereduction.dto.response.StatisticsSummaryResponse;
import com.example.alertnoisereduction.repository.NoiseReportRepository;
import com.example.alertnoisereduction.service.NoiseReductionStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final NoiseReductionStatisticsService statisticsService;
    private final NoiseReportRepository reportRepository;

    @PostMapping("/reports/daily")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateDailyReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reportDate,
            @RequestParam(required = false) Integer customerId) {
        Map<String, Object> result = statisticsService.generateDailyReport(reportDate, customerId);
        return ResponseEntity.ok(ApiResponse.success("Daily report generated", result));
    }

    @GetMapping("/reports")
    public ResponseEntity<ApiResponse<List<NoiseReportResponse>>> getReportList() {
        List<NoiseReportResponse> reports = reportRepository.findAll().stream()
                .map(NoiseReportResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(reports));
    }

    @GetMapping("/reports/date-range")
    public ResponseEntity<ApiResponse<List<NoiseReportResponse>>> getReportsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<NoiseReportResponse> reports = reportRepository.findByReportDateBetween(startDate, endDate).stream()
                .map(NoiseReportResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(reports));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<StatisticsSummaryResponse>> getSummaryStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer customerId) {
        StatisticsSummaryResponse summary = statisticsService.getSummaryStatistics(startDate, endDate, customerId);
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    @GetMapping("/trend")
    public ResponseEntity<ApiResponse<List<NoiseReportResponse>>> getNoiseTrend(
            @RequestParam(defaultValue = "30") Integer days) {
        List<NoiseReportResponse> trend = statisticsService.getNoiseTrend(days);
        return ResponseEntity.ok(ApiResponse.success(trend));
    }

    @GetMapping("/top-noisy")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getTopNoisyCustomers(
            @RequestParam(defaultValue = "10") Integer limit) {
        List<Map<String, Object>> customers = statisticsService.getTopNoisyCustomers(limit);
        return ResponseEntity.ok(ApiResponse.success(customers));
    }

    @GetMapping("/noise-reduction-rate")
    public ResponseEntity<ApiResponse<NoiseReductionRateResponse>> calculateNoiseReductionRate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        NoiseReductionRateResponse rate = statisticsService.calculateNoiseReductionRate(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(rate));
    }

    @GetMapping("/realtime")
    public ResponseEntity<ApiResponse<RealtimeStatsResponse>> getRealtimeStats() {
        RealtimeStatsResponse stats = statisticsService.getRealtimeStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}