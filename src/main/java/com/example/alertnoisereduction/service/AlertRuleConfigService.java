package com.example.alertnoisereduction.service;

import com.example.alertnoisereduction.dto.request.AlertRuleCreateRequest;
import com.example.alertnoisereduction.dto.request.AlertRuleUpdateRequest;
import com.example.alertnoisereduction.dto.request.SuppressWindowCreateRequest;
import com.example.alertnoisereduction.dto.response.AlertRuleResponse;
import com.example.alertnoisereduction.dto.response.RuleWithWindowsResponse;
import com.example.alertnoisereduction.dto.response.SuppressWindowResponse;
import com.example.alertnoisereduction.entity.AlertRule;
import com.example.alertnoisereduction.entity.SuppressWindow;
import com.example.alertnoisereduction.repository.AlertRuleRepository;
import com.example.alertnoisereduction.repository.SuppressWindowRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertRuleConfigService {

    private final AlertRuleRepository ruleRepository;
    private final SuppressWindowRepository windowRepository;

    @Transactional
    public Map<String, Object> createRule(AlertRuleCreateRequest ruleData) {
        List<AlertRule> existingRules = ruleRepository.findByMetricName(ruleData.getMetricName());
        if (existingRules.stream().anyMatch(r -> r.getName().equals(ruleData.getName()))) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", "Rule with this name already exists for metric");
            return result;
        }

        AlertRule rule = new AlertRule();
        rule.setName(ruleData.getName());
        rule.setMetricName(ruleData.getMetricName());
        rule.setThresholdValue(ruleData.getThresholdValue());
        rule.setThresholdType(ruleData.getThresholdType());
        rule.setWindowHours(ruleData.getWindowHours());
        rule.setPriorityWeight(ruleData.getPriorityWeight());

        AlertRule savedRule = ruleRepository.save(rule);

        if (ruleData.getWindowHours() > 0) {
            SuppressWindow defaultWindow = new SuppressWindow();
            defaultWindow.setAlertRule(savedRule);
            defaultWindow.setDurationHours(ruleData.getWindowHours() * 2);
            defaultWindow.setStrategy("merge");
            defaultWindow.setIsActive(true);
            windowRepository.save(defaultWindow);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("ruleId", savedRule.getId());
        result.put("name", savedRule.getName());
        result.put("metricName", savedRule.getMetricName());
        result.put("thresholdValue", savedRule.getThresholdValue());
        result.put("isActive", savedRule.getIsActive());
        return result;
    }

    @Transactional
    public Map<String, Object> updateRule(Integer ruleId, AlertRuleUpdateRequest ruleData) {
        Optional<AlertRule> ruleOpt = ruleRepository.findById(ruleId);
        if (ruleOpt.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", "Rule not found");
            return result;
        }

        AlertRule rule = ruleOpt.get();
        if (ruleData.getName() != null) rule.setName(ruleData.getName());
        if (ruleData.getMetricName() != null) rule.setMetricName(ruleData.getMetricName());
        if (ruleData.getThresholdValue() != null) rule.setThresholdValue(ruleData.getThresholdValue());
        if (ruleData.getThresholdType() != null) rule.setThresholdType(ruleData.getThresholdType());
        if (ruleData.getWindowHours() != null) rule.setWindowHours(ruleData.getWindowHours());
        if (ruleData.getPriorityWeight() != null) rule.setPriorityWeight(ruleData.getPriorityWeight());
        if (ruleData.getIsActive() != null) rule.setIsActive(ruleData.getIsActive());

        AlertRule updatedRule = ruleRepository.save(rule);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("ruleId", updatedRule.getId());
        return result;
    }

    @Transactional
    public Map<String, Object> deactivateRule(Integer ruleId) {
        Optional<AlertRule> ruleOpt = ruleRepository.findById(ruleId);
        if (ruleOpt.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", "Rule not found");
            return result;
        }

        AlertRule rule = ruleOpt.get();
        rule.setIsActive(false);
        ruleRepository.save(rule);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("ruleId", ruleId);
        result.put("isActive", false);
        return result;
    }

    public List<AlertRuleResponse> getRulesForMetric(String metricName) {
        return ruleRepository.findByMetricName(metricName).stream()
                .map(AlertRuleResponse::fromEntity).toList();
    }

    public List<AlertRuleResponse> getAllRules() {
        return ruleRepository.findAll().stream()
                .map(AlertRuleResponse::fromEntity).toList();
    }

    public RuleWithWindowsResponse getRuleWithWindows(Integer ruleId) {
        Optional<AlertRule> ruleOpt = ruleRepository.findById(ruleId);
        if (ruleOpt.isEmpty()) {
            return null;
        }

        AlertRule rule = ruleOpt.get();
        List<SuppressWindow> windows = windowRepository.findByRuleId(ruleId);

        RuleWithWindowsResponse response = new RuleWithWindowsResponse();
        response.setRule(AlertRuleResponse.fromEntity(rule));
        response.setSuppressWindows(windows.stream().map(SuppressWindowResponse::fromEntity).toList());
        return response;
    }

    @Transactional
    public Map<String, Object> addSuppressWindow(Integer ruleId, SuppressWindowCreateRequest windowData) {
        Optional<AlertRule> ruleOpt = ruleRepository.findById(ruleId);
        if (ruleOpt.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", "Rule not found");
            return result;
        }

        AlertRule rule = ruleOpt.get();
        SuppressWindow window = new SuppressWindow();
        window.setAlertRule(rule);
        window.setDurationHours(windowData.getDurationHours());
        window.setStrategy(windowData.getStrategy());
        window.setIsActive(windowData.getIsActive());

        SuppressWindow savedWindow = windowRepository.save(window);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("windowId", savedWindow.getId());
        result.put("ruleId", ruleId);
        result.put("durationHours", savedWindow.getDurationHours());
        result.put("strategy", savedWindow.getStrategy());
        return result;
    }

    @Transactional
    public Map<String, Object> deleteRule(Integer ruleId) {
        Optional<AlertRule> ruleOpt = ruleRepository.findById(ruleId);
        if (ruleOpt.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", "Rule not found");
            return result;
        }

        ruleRepository.deleteById(ruleId);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        return result;
    }
}