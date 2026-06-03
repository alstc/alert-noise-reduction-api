package com.example.alertnoisereduction.service;

import com.example.alertnoisereduction.dto.response.AlertExplanationResponse;
import com.example.alertnoisereduction.entity.AlertEvent;
import com.example.alertnoisereduction.entity.AlertExplanation;
import com.example.alertnoisereduction.entity.AlertRule;
import com.example.alertnoisereduction.repository.AlertEventRepository;
import com.example.alertnoisereduction.repository.AlertExplanationRepository;
import com.example.alertnoisereduction.repository.AlertRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertExplanationGenerator {

    private final AlertExplanationRepository explanationRepository;
    private final AlertEventRepository eventRepository;
    private final AlertRuleRepository ruleRepository;

    @Transactional
    public AlertExplanation generateExplanation(Integer eventId, Double hitValue, Double thresholdValue,
                                               Double deviationPercentage, String reason, String calculationDetail) {
        Optional<AlertExplanation> existingOpt = explanationRepository.findByAlertEventId(eventId);
        
        if (existingOpt.isPresent()) {
            AlertExplanation existing = existingOpt.get();
            existing.setHitValue(hitValue);
            existing.setThresholdValue(thresholdValue);
            existing.setDeviationPercentage(deviationPercentage);
            existing.setReason(reason);
            existing.setCalculationDetail(calculationDetail);
            return explanationRepository.save(existing);
        }

        AlertEvent event = eventRepository.findById(eventId).orElse(null);
        if (event == null) {
            throw new IllegalArgumentException("Event not found");
        }

        AlertExplanation explanation = new AlertExplanation();
        explanation.setAlertEvent(event);
        explanation.setHitValue(hitValue);
        explanation.setThresholdValue(thresholdValue);
        explanation.setDeviationPercentage(deviationPercentage);
        explanation.setReason(reason);
        explanation.setCalculationDetail(calculationDetail);
        return explanationRepository.save(explanation);
    }

    @Transactional
    public Map<String, Object> generateForDeclineEvent(Integer eventId, Double currentValue, 
                                                      Double previousValue, Double thresholdRate, Integer windowDays) {
        Optional<AlertEvent> eventOpt = eventRepository.findById(eventId);
        if (eventOpt.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", "Event not found");
            return result;
        }

        AlertEvent event = eventOpt.get();
        Optional<AlertRule> ruleOpt = ruleRepository.findById(event.getAlertRule().getId());
        if (ruleOpt.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", "Rule not found");
            return result;
        }

        AlertRule rule = ruleOpt.get();
        double declineRate = previousValue != 0 ? (previousValue - currentValue) / previousValue : 0;
        double deviation = thresholdRate != 0 ? Math.abs(declineRate - thresholdRate) / thresholdRate * 100 : 0;

        String reason = String.format("指标 %s 连续下降，当前值 %.2f，相比前值 %.2f 下降 %.1f%%，超过阈值 %.1f%%",
                rule.getMetricName(), currentValue, previousValue, declineRate * 100, thresholdRate * 100);

        String calculationDetail = String.format("下降率 = (%.2f - %.2f) / %.2f = %.2f%%\n窗口期: %d 天\n偏差 = |%.2f%% - %.2f%%| / %.2f%% = %.2f%%",
                previousValue, currentValue, previousValue, declineRate * 100, windowDays,
                declineRate * 100, thresholdRate * 100, thresholdRate * 100, deviation);

        AlertExplanation explanation = generateExplanation(eventId, currentValue, thresholdRate, deviation, reason, calculationDetail);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("explanationId", explanation.getId());
        result.put("reason", reason);
        result.put("calculationDetail", calculationDetail);
        result.put("declineRate", declineRate * 100);
        result.put("thresholdRate", thresholdRate * 100);
        return result;
    }

    @Transactional
    public Map<String, Object> generateForAbsoluteThresholdEvent(Integer eventId, Double hitValue, Double threshold) {
        Optional<AlertEvent> eventOpt = eventRepository.findById(eventId);
        if (eventOpt.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", "Event not found");
            return result;
        }

        AlertEvent event = eventOpt.get();
        Optional<AlertRule> ruleOpt = ruleRepository.findById(event.getAlertRule().getId());
        if (ruleOpt.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", "Rule not found");
            return result;
        }

        AlertRule rule = ruleOpt.get();
        double deviation = threshold != 0 ? Math.abs(hitValue - threshold) / threshold * 100 : 0;

        String reason = hitValue > threshold 
                ? String.format("指标 %s 值 %.2f 超过绝对阈值 %.2f", rule.getMetricName(), hitValue, threshold)
                : String.format("指标 %s 值 %.2f 低于绝对阈值 %.2f", rule.getMetricName(), hitValue, threshold);

        String calculationDetail = String.format("命中值 = %.2f\n阈值 = %.2f\n偏差率 = |%.2f - %.2f| / %.2f * 100 = %.2f%%",
                hitValue, threshold, hitValue, threshold, threshold, deviation);

        AlertExplanation explanation = generateExplanation(eventId, hitValue, threshold, deviation, reason, calculationDetail);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("explanationId", explanation.getId());
        result.put("reason", reason);
        result.put("calculationDetail", calculationDetail);
        result.put("deviationPercentage", deviation);
        return result;
    }

    public AlertExplanationResponse getExplanation(Integer eventId) {
        Optional<AlertExplanation> explanationOpt = explanationRepository.findByAlertEventId(eventId);
        return explanationOpt.map(AlertExplanationResponse::fromEntity).orElse(null);
    }

    public Map<String, Object> getExplanationWithEvent(Integer eventId) {
        Optional<AlertExplanation> explanationOpt = explanationRepository.findByAlertEventId(eventId);
        if (explanationOpt.isEmpty()) {
            return null;
        }

        AlertExplanation explanation = explanationOpt.get();
        AlertEvent event = explanation.getAlertEvent();
        AlertRule rule = event.getAlertRule();

        Map<String, Object> result = new HashMap<>();
        
        Map<String, Object> explanationMap = new HashMap<>();
        explanationMap.put("id", explanation.getId());
        explanationMap.put("hitValue", explanation.getHitValue());
        explanationMap.put("thresholdValue", explanation.getThresholdValue());
        explanationMap.put("deviationPercentage", explanation.getDeviationPercentage());
        explanationMap.put("reason", explanation.getReason());
        explanationMap.put("calculationDetail", explanation.getCalculationDetail());
        result.put("explanation", explanationMap);

        Map<String, Object> eventMap = new HashMap<>();
        eventMap.put("id", event.getId());
        eventMap.put("customerId", event.getCustomer().getId());
        eventMap.put("ruleId", event.getAlertRule().getId());
        eventMap.put("status", event.getStatus());
        eventMap.put("priorityScore", event.getPriorityScore());
        eventMap.put("triggeredValue", event.getTriggeredValue());
        result.put("event", eventMap);

        Map<String, Object> ruleMap = new HashMap<>();
        ruleMap.put("id", rule.getId());
        ruleMap.put("name", rule.getName());
        ruleMap.put("metricName", rule.getMetricName());
        ruleMap.put("thresholdValue", rule.getThresholdValue());
        ruleMap.put("thresholdType", rule.getThresholdType());
        result.put("rule", ruleMap);

        return result;
    }
}