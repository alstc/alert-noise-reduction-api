package com.example.alertnoisereduction.controller;

import com.example.alertnoisereduction.dto.request.AlertRuleCreateRequest;
import com.example.alertnoisereduction.dto.request.AlertRuleUpdateRequest;
import com.example.alertnoisereduction.dto.request.SuppressWindowCreateRequest;
import com.example.alertnoisereduction.dto.response.AlertRuleResponse;
import com.example.alertnoisereduction.dto.response.ApiResponse;
import com.example.alertnoisereduction.dto.response.RuleWithWindowsResponse;
import com.example.alertnoisereduction.service.AlertRuleConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/rules")
@RequiredArgsConstructor
public class AlertRuleController {

    private final AlertRuleConfigService alertRuleConfigService;

    @PostMapping("/")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createRule(
            @Valid @RequestBody AlertRuleCreateRequest request) {
        Map<String, Object> result = alertRuleConfigService.createRule(request);
        if (!(Boolean) result.get("success")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error((String) result.get("error")));
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Rule created successfully", result));
    }

    @GetMapping("/")
    public ResponseEntity<ApiResponse<List<AlertRuleResponse>>> getAllRules() {
        List<AlertRuleResponse> rules = alertRuleConfigService.getAllRules();
        return ResponseEntity.ok(ApiResponse.success(rules));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AlertRuleResponse>> getRuleById(@PathVariable Integer id) {
        RuleWithWindowsResponse ruleWithWindows = alertRuleConfigService.getRuleWithWindows(id);
        if (ruleWithWindows == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Rule not found"));
        }
        return ResponseEntity.ok(ApiResponse.success(ruleWithWindows.getRule()));
    }

    @GetMapping("/{id}/detail")
    public ResponseEntity<ApiResponse<RuleWithWindowsResponse>> getRuleWithWindows(@PathVariable Integer id) {
        RuleWithWindowsResponse ruleWithWindows = alertRuleConfigService.getRuleWithWindows(id);
        if (ruleWithWindows == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Rule not found"));
        }
        return ResponseEntity.ok(ApiResponse.success(ruleWithWindows));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateRule(
            @PathVariable Integer id,
            @Valid @RequestBody AlertRuleUpdateRequest request) {
        Map<String, Object> result = alertRuleConfigService.updateRule(id, request);
        if (!(Boolean) result.get("success")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error((String) result.get("error")));
        }
        return ResponseEntity.ok(ApiResponse.success("Rule updated successfully", result));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRule(@PathVariable Integer id) {
        Map<String, Object> result = alertRuleConfigService.deleteRule(id);
        if (!(Boolean) result.get("success")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error((String) result.get("error")));
        }
        return ResponseEntity.ok(ApiResponse.success("Rule deleted successfully", null));
    }

    @PostMapping("/{id}/windows")
    public ResponseEntity<ApiResponse<Map<String, Object>>> addSuppressWindow(
            @PathVariable Integer id,
            @Valid @RequestBody SuppressWindowCreateRequest request) {
        request.setRuleId(id);
        Map<String, Object> result = alertRuleConfigService.addSuppressWindow(id, request);
        if (!(Boolean) result.get("success")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error((String) result.get("error")));
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Suppress window added successfully", result));
    }

    @GetMapping("/metric/{metricName}")
    public ResponseEntity<ApiResponse<List<AlertRuleResponse>>> getRulesForMetric(@PathVariable String metricName) {
        List<AlertRuleResponse> rules = alertRuleConfigService.getRulesForMetric(metricName);
        return ResponseEntity.ok(ApiResponse.success(rules));
    }
}