package com.example.alertnoisereduction.controller;

import com.example.alertnoisereduction.dto.response.ApiResponse;
import com.example.alertnoisereduction.dto.response.ShadowAlertResponse;
import com.example.alertnoisereduction.service.KeyCustomerEscalationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/escalation")
@RequiredArgsConstructor
public class EscalationController {

    private final KeyCustomerEscalationService keyCustomerEscalationService;

    @PostMapping("/shadow")
    public ResponseEntity<ApiResponse<ShadowAlertResponse>> createShadowAlert(
            @RequestParam Integer customerId,
            @RequestParam Integer ruleId,
            @RequestParam Double triggeredValue,
            @RequestParam Double priorityScore) {
        ShadowAlertResponse response = keyCustomerEscalationService.createShadowAlert(
                customerId, ruleId, triggeredValue, priorityScore);
        if (!Boolean.TRUE.equals(response.getSuccess())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(response.getReason()));
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Shadow alert created successfully", response));
    }

    @GetMapping("/shadows")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getShadowAlerts(
            @RequestParam(required = false) Integer customerId) {
        List<Map<String, Object>> shadows = keyCustomerEscalationService.getShadowAlerts(customerId);
        return ResponseEntity.ok(ApiResponse.success(shadows));
    }

    @PostMapping("/escalate/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> escalateAlert(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "manual") String reason) {
        Map<String, Object> result = keyCustomerEscalationService.escalateToPriority(id, reason);
        if (!(Boolean) result.get("success")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error((String) result.get("reason")));
        }
        return ResponseEntity.ok(ApiResponse.success("Alert escalated successfully", result));
    }

    @GetMapping("/candidates")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getEscalationCandidates(
            @RequestParam(defaultValue = "5.0") Double minPriority) {
        List<Map<String, Object>> candidates = keyCustomerEscalationService.getEscalationCandidates(minPriority);
        return ResponseEntity.ok(ApiResponse.success(candidates));
    }

    @PostMapping("/suppress-but-shadow")
    public ResponseEntity<ApiResponse<Map<String, Object>>> suppressButShadow(
            @RequestParam Integer customerId,
            @RequestParam Integer ruleId,
            @RequestParam Double triggeredValue,
            @RequestParam Double priorityScore) {
        Map<String, Object> result = keyCustomerEscalationService.suppressButShadow(
                customerId, ruleId, triggeredValue, priorityScore);
        if (!(Boolean) result.get("success")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error((String) result.get("reason")));
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Suppressed with shadow alert", result));
    }
}