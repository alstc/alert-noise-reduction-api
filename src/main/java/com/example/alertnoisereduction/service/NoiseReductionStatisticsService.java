package com.example.alertnoisereduction.service;

import com.example.alertnoisereduction.dto.response.NoiseReductionRateResponse;
import com.example.alertnoisereduction.dto.response.NoiseReportResponse;
import com.example.alertnoisereduction.dto.response.RealtimeStatsResponse;
import com.example.alertnoisereduction.dto.response.StatisticsSummaryResponse;
import com.example.alertnoisereduction.entity.AlertEvent;
import com.example.alertnoisereduction.entity.NoiseReport;
import com.example.alertnoisereduction.repository.AlertEventRepository;
import com.example.alertnoisereduction.repository.NoiseReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NoiseReductionStatisticsService {

    private final NoiseReportRepository reportRepository;
    private final AlertEventRepository eventRepository;

    @Transactional
    public Map<String, Object> generateDailyReport(LocalDate reportDate, Integer customerId) {
        LocalDateTime startDatetime = reportDate.atStartOfDay();
        LocalDateTime endDatetime = reportDate.atTime(23, 59, 59);

        List<AlertEvent> events = eventRepository.findByOccurredAtBetween(startDatetime, endDatetime);
        if (customerId != null) {
            events = events.stream()
                    .filter(e -> e.getCustomer().getId().equals(customerId))
                    .collect(Collectors.toList());
        }

        int totalTriggers = events.size();
        int duplicateCount = (int) events.stream().filter(e -> "merged".equals(e.getStatus())).count();
        int suppressedCount = (int) events.stream()
                .filter(e -> Boolean.TRUE.equals(e.getIsSuppressed()) && !Boolean.TRUE.equals(e.getIsShadow()))
                .count();
        int finalAlerts = totalTriggers - duplicateCount - suppressedCount;
        double suppressionRate = totalTriggers > 0 ? (double) (duplicateCount + suppressedCount) / totalTriggers : 0;

        Optional<NoiseReport> existingOpt = reportRepository.findByReportDate(reportDate);
        NoiseReport report;

        if (existingOpt.isPresent()) {
            report = existingOpt.get();
            report.setTotalTriggers(totalTriggers);
            report.setDuplicateCount(duplicateCount);
            report.setSuppressedCount(suppressedCount);
            report.setFinalAlerts(finalAlerts);
            report.setSuppressionRate(suppressionRate);
            if (customerId != null) {
                report.setCustomerId(customerId);
            }
        } else {
            report = new NoiseReport();
            report.setReportDate(reportDate);
            report.setCustomerId(customerId);
            report.setTotalTriggers(totalTriggers);
            report.setDuplicateCount(duplicateCount);
            report.setSuppressedCount(suppressedCount);
            report.setFinalAlerts(finalAlerts);
            report.setSuppressionRate(suppressionRate);
        }

        NoiseReport savedReport = reportRepository.save(report);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("reportId", savedReport.getId());
        result.put("reportDate", reportDate.toString());
        result.put("customerId", customerId);
        result.put("totalTriggers", totalTriggers);
        result.put("duplicateCount", duplicateCount);
        result.put("suppressedCount", suppressedCount);
        result.put("finalAlerts", finalAlerts);
        result.put("suppressionRate", suppressionRate);
        return result;
    }

    public StatisticsSummaryResponse getSummaryStatistics(LocalDate startDate, LocalDate endDate, Integer customerId) {
        List<NoiseReport> reports = reportRepository.findByReportDateBetween(startDate, endDate);
        if (customerId != null) {
            reports = reports.stream()
                    .filter(r -> customerId.equals(r.getCustomerId()))
                    .collect(Collectors.toList());
        }

        if (reports.isEmpty()) {
            StatisticsSummaryResponse response = new StatisticsSummaryResponse();
            response.setTotalTriggers(0);
            response.setTotalDuplicates(0);
            response.setTotalSuppressed(0);
            response.setTotalFinalAlerts(0);
            response.setOverallSuppressionRate(0);
            response.setReportCount(0);
            return response;
        }

        int totalTriggers = reports.stream().mapToInt(NoiseReport::getTotalTriggers).sum();
        int totalDuplicates = reports.stream().mapToInt(NoiseReport::getDuplicateCount).sum();
        int totalSuppressed = reports.stream().mapToInt(NoiseReport::getSuppressedCount).sum();
        int totalFinal = reports.stream().mapToInt(NoiseReport::getFinalAlerts).sum();

        StatisticsSummaryResponse response = new StatisticsSummaryResponse();
        response.setTotalTriggers(totalTriggers);
        response.setTotalDuplicates(totalDuplicates);
        response.setTotalSuppressed(totalSuppressed);
        response.setTotalFinalAlerts(totalFinal);
        response.setOverallSuppressionRate(totalTriggers > 0 ? (double) (totalDuplicates + totalSuppressed) / totalTriggers : 0);
        response.setReportCount(reports.size());
        
        Map<String, String> dateRange = new HashMap<>();
        dateRange.put("start", startDate.toString());
        dateRange.put("end", endDate.toString());
        response.setDateRange(dateRange);
        
        return response;
    }

    public List<NoiseReportResponse> getNoiseTrend(Integer days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minus(days, ChronoUnit.DAYS);

        List<NoiseReport> reports = reportRepository.findByReportDateBetween(startDate, endDate);
        return reports.stream()
                .sorted(Comparator.comparing(NoiseReport::getReportDate))
                .map(NoiseReportResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getTopNoisyCustomers(Integer limit) {
        List<NoiseReport> reports = reportRepository.findAll();

        Map<Integer, Map<String, Object>> customerStats = new HashMap<>();
        for (NoiseReport report : reports) {
            if (report.getCustomerId() != null) {
                customerStats.computeIfAbsent(report.getCustomerId(), k -> {
                    Map<String, Object> stats = new HashMap<>();
                    stats.put("customerId", k);
                    stats.put("totalTriggers", 0);
                    stats.put("totalDuplicates", 0);
                    stats.put("totalSuppressed", 0);
                    stats.put("reportCount", 0);
                    return stats;
                });

                Map<String, Object> stats = customerStats.get(report.getCustomerId());
                stats.put("totalTriggers", (int) stats.get("totalTriggers") + report.getTotalTriggers());
                stats.put("totalDuplicates", (int) stats.get("totalDuplicates") + report.getDuplicateCount());
                stats.put("totalSuppressed", (int) stats.get("totalSuppressed") + report.getSuppressedCount());
                stats.put("reportCount", (int) stats.get("reportCount") + 1);
            }
        }

        return customerStats.values().stream()
                .sorted((a, b) -> Integer.compare((int) b.get("totalTriggers"), (int) a.get("totalTriggers")))
                .limit(limit)
                .map(stats -> {
                    int total = (int) stats.get("totalTriggers");
                    int dup = (int) stats.get("totalDuplicates");
                    int sup = (int) stats.get("totalSuppressed");
                    stats.put("finalAlerts", total - dup - sup);
                    stats.put("suppressionRate", total > 0 ? (double) (dup + sup) / total : 0);
                    return stats;
                })
                .collect(Collectors.toList());
    }

    public NoiseReductionRateResponse calculateNoiseReductionRate(LocalDate startDate, LocalDate endDate) {
        LocalDate currentStart = startDate;
        LocalDate currentEnd = endDate;
        int periodDays = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
        LocalDate previousStart = startDate.minus(periodDays, ChronoUnit.DAYS);
        LocalDate previousEnd = startDate.minus(1, ChronoUnit.DAYS);

        StatisticsSummaryResponse currentStats = getSummaryStatistics(currentStart, currentEnd, null);
        StatisticsSummaryResponse previousStats = getSummaryStatistics(previousStart, previousEnd, null);

        double currentRate = currentStats.getOverallSuppressionRate();
        double previousRate = previousStats.getOverallSuppressionRate();
        double rateChange = currentRate - previousRate;

        Map<String, Object> currentPeriod = new HashMap<>();
        currentPeriod.put("start", currentStart.toString());
        currentPeriod.put("end", currentEnd.toString());
        currentPeriod.put("suppressionRate", currentRate);
        currentPeriod.put("totalTriggers", currentStats.getTotalTriggers());
        currentPeriod.put("finalAlerts", currentStats.getTotalFinalAlerts());

        Map<String, Object> previousPeriod = new HashMap<>();
        previousPeriod.put("start", previousStart.toString());
        previousPeriod.put("end", previousEnd.toString());
        previousPeriod.put("suppressionRate", previousRate);
        previousPeriod.put("totalTriggers", previousStats.getTotalTriggers());
        previousPeriod.put("finalAlerts", previousStats.getTotalFinalAlerts());

        NoiseReductionRateResponse response = new NoiseReductionRateResponse();
        response.setCurrentPeriod(currentPeriod);
        response.setPreviousPeriod(previousPeriod);
        response.setRateChange(rateChange);
        response.setImprovement(rateChange > 0);
        return response;
    }

    public RealtimeStatsResponse getRealtimeStats() {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime now = LocalDateTime.now();

        List<AlertEvent> events = eventRepository.findByOccurredAtBetween(todayStart, now);

        int total = events.size();
        int suppressed = (int) events.stream().filter(AlertEvent::getIsSuppressed).count();
        int firing = (int) events.stream().filter(e -> "firing".equals(e.getStatus())).count();
        int shadow = (int) events.stream().filter(AlertEvent::getIsShadow).count();

        RealtimeStatsResponse response = new RealtimeStatsResponse();
        response.setTimestamp(now.toString());
        response.setDate(today.toString());
        response.setTotalEventsToday(total);
        response.setSuppressedEventsToday(suppressed);
        response.setFiringEventsToday(firing);
        response.setShadowEventsToday(shadow);
        response.setActiveAlerts(firing);
        response.setSuppressionRateToday(total > 0 ? (double) suppressed / total : 0);
        return response;
    }
}