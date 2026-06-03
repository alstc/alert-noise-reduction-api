package com.example.alertnoisereduction.controller;

import com.example.alertnoisereduction.dto.request.PriorityCalculateRequest;
import com.example.alertnoisereduction.dto.request.SlopeCalculateRequest;
import com.example.alertnoisereduction.dto.request.SuppressionCheckRequest;
import com.example.alertnoisereduction.dto.response.ApiResponse;
import com.example.alertnoisereduction.dto.response.MergeCheckResponse;
import com.example.alertnoisereduction.dto.response.PriorityResponse;
import com.example.alertnoisereduction.dto.response.SuppressionCheckResponse;
import com.example.alertnoisereduction.dto.response.TrendResponse;
import com.example.alertnoisereduction.entity.AlertRule;
import com.example.alertnoisereduction.entity.Customer;
import com.example.alertnoisereduction.repository.AlertRuleRepository;
import com.example.alertnoisereduction.repository.CustomerRepository;
import com.example.alertnoisereduction.service.DuplicateAlertMerger;
import com.example.alertnoisereduction.service.MetricIngestionService;
import com.example.alertnoisereduction.service.SuppressionWindowCalculator;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/calculation")
@RequiredArgsConstructor
public class CalculationController {

    private final SuppressionWindowCalculator suppressionWindowCalculator;
    private final DuplicateAlertMerger duplicateAlertMerger;
    private final MetricIngestionService metricIngestionService;
    private final CustomerRepository customerRepository;
    private final AlertRuleRepository ruleRepository;

    @PostMapping("/suppression-check")
    public ResponseEntity<ApiResponse<SuppressionCheckResponse>> suppressionCheck(
            @Valid @RequestBody SuppressionCheckRequest request) {
        SuppressionCheckResponse response = suppressionWindowCalculator.simulateSuppression(
                request.getCustomerId(), request.getRuleId(), 
                request.getMetricValue() != null ? request.getMetricValue() : 0.0,
                request.getThreshold() != null ? request.getThreshold() : 0.0);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/merge-check")
    public ResponseEntity<ApiResponse<MergeCheckResponse>> mergeCheck(
            @RequestParam Integer customerId,
            @RequestParam Integer ruleId) {
        MergeCheckResponse response = duplicateAlertMerger.mergeCandidateCheck(customerId, ruleId, LocalDateTime.now());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/priority-calculate")
    public ResponseEntity<ApiResponse<PriorityResponse>> priorityCalculate(
            @Valid @RequestBody PriorityCalculateRequest request) {
        Optional<Customer> customerOpt = customerRepository.findById(request.getCustomerId());
        Optional<AlertRule> ruleOpt = ruleRepository.findById(request.getRuleId());

        if (customerOpt.isEmpty() || ruleOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Customer or Rule not found"));
        }

        Customer customer = customerOpt.get();
        AlertRule rule = ruleOpt.get();

        double basePriority = rule.getPriorityWeight() != null ? rule.getPriorityWeight() : 1.0;
        
        double levelMultiplier = switch (customer.getLevel()) {
            case "P1" -> 3.0;
            case "P2" -> 2.0;
            default -> 1.0;
        };

        double deviationPercentage = request.getDeviationPercentage() != null ? request.getDeviationPercentage() : 0;
        double deviationMultiplier = 1.0 + (deviationPercentage / 100.0);

        int durationDays = request.getDurationDays() != null ? request.getDurationDays() : 1;
        double durationMultiplier = 1.0 + (durationDays * 0.1);

        double priorityScore = basePriority * levelMultiplier * deviationMultiplier * durationMultiplier;

        String calculationDetail = String.format(
            "基础优先级 = %.1f\n客户等级 = %s, 等级乘数 = %.1f\n偏差百分比 = %.2f%%, 偏差乘数 = %.2f\n持续天数 = %d, 时长乘数 = %.2f\n最终优先级 = %.1f × %.1f × %.2f × %.2f = %.2f",
            basePriority, customer.getLevel(), levelMultiplier,
            deviationPercentage, deviationMultiplier,
            durationDays, durationMultiplier,
            basePriority, levelMultiplier, deviationMultiplier, durationMultiplier, priorityScore
        );

        PriorityResponse response = new PriorityResponse();
        response.setPriorityScore(priorityScore);
        response.setBaseWeight(basePriority);
        response.setLevelMultiplier(levelMultiplier);
        response.setDeviationMultiplier(deviationMultiplier);
        response.setDurationMultiplier(durationMultiplier);
        response.setCustomerLevel(customer.getLevel());
        response.setTriggeredValue(request.getTriggeredValue());
        response.setDeviationPercentage(deviationPercentage);
        response.setDurationDays(durationDays);
        response.setCalculationDetail(calculationDetail);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/slope-calculate")
    public ResponseEntity<ApiResponse<TrendResponse>> slopeCalculate(
            @Valid @RequestBody SlopeCalculateRequest request) {
        TrendResponse trend = metricIngestionService.calculateTrend(
                request.getCustomerId(), request.getMetricName(), 
                request.getDays() != null ? request.getDays() : 7);
        return ResponseEntity.ok(ApiResponse.success(trend));
    }
}