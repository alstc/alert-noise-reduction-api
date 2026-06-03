package com.example.alertnoisereduction.service;

import com.example.alertnoisereduction.dto.response.SuppressionCheckResponse;
import com.example.alertnoisereduction.dto.response.SuppressionInfoResponse;
import com.example.alertnoisereduction.dto.response.SuppressWindowResponse;
import com.example.alertnoisereduction.entity.AlertEvent;
import com.example.alertnoisereduction.entity.AlertRule;
import com.example.alertnoisereduction.entity.SuppressWindow;
import com.example.alertnoisereduction.repository.AlertEventRepository;
import com.example.alertnoisereduction.repository.AlertRuleRepository;
import com.example.alertnoisereduction.repository.SuppressWindowRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SuppressionWindowCalculator {

    private final AlertEventRepository eventRepository;
    private final SuppressWindowRepository windowRepository;
    private final AlertRuleRepository ruleRepository;

    public Map<String, Object> calculateSuppression(Integer customerId, Integer ruleId, LocalDateTime triggeredAt) {
        Optional<AlertRule> ruleOpt = ruleRepository.findById(ruleId);
        if (ruleOpt.isEmpty() || !ruleOpt.get().getIsActive()) {
            Map<String, Object> result = new HashMap<>();
            result.put("isSuppressed", false);
            result.put("reason", "rule_inactive");
            result.put("windowInfo", null);
            return result;
        }

        List<SuppressWindow> windows = windowRepository.findByRuleIdAndIsActiveTrue(ruleId);
        if (windows.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("isSuppressed", false);
            result.put("reason", "no_window");
            result.put("windowInfo", null);
            return result;
        }

        for (SuppressWindow window : windows) {
            LocalDateTime cutoffTime = triggeredAt.minus(window.getDurationHours(), ChronoUnit.HOURS);
            List<AlertEvent> recentEvents = eventRepository.findByCustomerIdAndRuleIdAndOccurredAtBetween(
                    customerId, ruleId, cutoffTime, triggeredAt);

            if (!recentEvents.isEmpty()) {
                String strategy = window.getStrategy();
                Map<String, Object> result = new HashMap<>();
                result.put("isSuppressed", true);
                result.put("reason", "suppressed_" + strategy);
                
                Map<String, Object> windowInfo = new HashMap<>();
                windowInfo.put("windowId", window.getId());
                windowInfo.put("durationHours", window.getDurationHours());
                windowInfo.put("strategy", strategy);
                windowInfo.put("matchingEventCount", recentEvents.size());
                result.put("windowInfo", windowInfo);
                return result;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("isSuppressed", false);
        result.put("reason", "not_suppressed");
        result.put("windowInfo", null);
        return result;
    }

    public SuppressionInfoResponse getSuppressionInfo(Integer eventId) {
        Optional<AlertEvent> eventOpt = eventRepository.findById(eventId);
        if (eventOpt.isEmpty()) {
            return null;
        }

        AlertEvent event = eventOpt.get();
        List<SuppressWindow> windows = windowRepository.findByRuleId(event.getAlertRule().getId());

        SuppressionInfoResponse response = new SuppressionInfoResponse();
        response.setEventId(eventId);
        response.setCustomerId(event.getCustomer().getId());
        response.setRuleId(event.getAlertRule().getId());
        response.setIsSuppressed(event.getIsSuppressed());
        response.setActiveWindows(windows.stream().map(SuppressWindowResponse::fromEntity).toList());
        return response;
    }

    public SuppressionCheckResponse simulateSuppression(Integer customerId, Integer ruleId, 
                                                       Double metricValue, Double threshold) {
        LocalDateTime triggeredAt = LocalDateTime.now();
        Map<String, Object> suppressionResult = calculateSuppression(customerId, ruleId, triggeredAt);

        boolean isSuppressed = (Boolean) suppressionResult.get("isSuppressed");
        String reason = (String) suppressionResult.get("reason");
        Map<String, Object> windowInfo = (Map<String, Object>) suppressionResult.get("windowInfo");

        double deviation = threshold != 0 ? Math.abs(metricValue - threshold) / threshold * 100 : 0;

        SuppressionCheckResponse response = new SuppressionCheckResponse();
        response.setWouldTrigger(true);
        response.setWouldSuppress(isSuppressed);
        response.setSuppressionReason(reason);
        response.setMetricValue(metricValue);
        response.setThreshold(threshold);
        response.setDeviationPercentage(deviation);
        response.setSimulationTime(triggeredAt.toString());

        if (windowInfo != null) {
            SuppressWindowResponse windowResponse = new SuppressWindowResponse();
            windowResponse.setId((Integer) windowInfo.get("windowId"));
            windowResponse.setDurationHours((Integer) windowInfo.get("durationHours"));
            windowResponse.setStrategy((String) windowInfo.get("strategy"));
            response.setWindowInfo(windowResponse);
        }

        return response;
    }

    public Map<String, Object> getSuppressionStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        List<AlertEvent> events = eventRepository.findByOccurredAtBetween(startDate, endDate);

        int total = events.size();
        int suppressed = (int) events.stream().filter(AlertEvent::getIsSuppressed).count();
        int shadow = (int) events.stream().filter(AlertEvent::getIsShadow).count();

        Map<String, Object> result = new HashMap<>();
        result.put("totalEvents", total);
        result.put("suppressedEvents", suppressed);
        result.put("shadowEvents", shadow);
        result.put("activeEvents", total - suppressed);
        result.put("suppressionRate", total > 0 ? (double) suppressed / total : 0);
        return result;
    }
}