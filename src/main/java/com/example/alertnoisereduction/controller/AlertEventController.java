package com.example.alertnoisereduction.controller;

import com.example.alertnoisereduction.dto.request.AlertEventCreateRequest;
import com.example.alertnoisereduction.dto.response.AlertEventResponse;
import com.example.alertnoisereduction.dto.response.ApiResponse;
import com.example.alertnoisereduction.dto.response.MergeResultResponse;
import com.example.alertnoisereduction.dto.response.SuppressionCheckResponse;
import com.example.alertnoisereduction.dto.response.SuppressionInfoResponse;
import com.example.alertnoisereduction.service.AlertEventService;
import com.example.alertnoisereduction.service.DuplicateAlertMerger;
import com.example.alertnoisereduction.service.SuppressionWindowCalculator;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
public class AlertEventController {

    private final AlertEventService alertEventService;
    private final SuppressionWindowCalculator suppressionWindowCalculator;
    private final DuplicateAlertMerger duplicateAlertMerger;

    @PostMapping("/")
    public ResponseEntity<ApiResponse<AlertEventResponse>> createAlertEvent(
            @Valid @RequestBody AlertEventCreateRequest request) {
        AlertEventResponse event = alertEventService.createAlertEvent(request);
        if (event == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Customer or Rule not found"));
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Alert event created successfully", event));
    }

    @GetMapping("/")
    public ResponseEntity<ApiResponse<List<AlertEventResponse>>> getAllAlertEvents() {
        List<AlertEventResponse> events = alertEventService.getAllAlertEvents();
        return ResponseEntity.ok(ApiResponse.success(events));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AlertEventResponse>> getAlertEventById(@PathVariable Integer id) {
        AlertEventResponse event = alertEventService.getAlertEventById(id);
        if (event == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Alert event not found"));
        }
        return ResponseEntity.ok(ApiResponse.success(event));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<AlertEventResponse>> updateAlertEventStatus(
            @PathVariable Integer id,
            @RequestParam String status) {
        AlertEventResponse event = alertEventService.updateAlertEventStatus(id, status);
        if (event == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Alert event not found"));
        }
        return ResponseEntity.ok(ApiResponse.success("Status updated successfully", event));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<AlertEventResponse>>> getAlertEventsByCustomerId(
            @PathVariable Integer customerId) {
        List<AlertEventResponse> events = alertEventService.getAlertEventsByCustomerId(customerId);
        return ResponseEntity.ok(ApiResponse.success(events));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<AlertEventResponse>>> getAlertEventsByStatus(@PathVariable String status) {
        List<AlertEventResponse> events = alertEventService.getAlertEventsByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(events));
    }

    @GetMapping("/{id}/suppression-info")
    public ResponseEntity<ApiResponse<SuppressionInfoResponse>> getSuppressionInfo(@PathVariable Integer id) {
        SuppressionInfoResponse info = suppressionWindowCalculator.getSuppressionInfo(id);
        if (info == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Alert event not found"));
        }
        return ResponseEntity.ok(ApiResponse.success(info));
    }

    @PostMapping("/{id}/suppress")
    public ResponseEntity<ApiResponse<SuppressionCheckResponse>> simulateSuppression(
            @PathVariable Integer id) {
        AlertEventResponse event = alertEventService.getAlertEventById(id);
        if (event == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Alert event not found"));
        }
        SuppressionCheckResponse response = suppressionWindowCalculator.simulateSuppression(
                event.getCustomerId(), event.getRuleId(), 
                event.getTriggeredValue() != null ? event.getTriggeredValue() : 0.0,
                event.getThresholdValue() != null ? event.getThresholdValue() : 0.0);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{id}/merge")
    public ResponseEntity<ApiResponse<MergeResultResponse>> performMerge(@PathVariable Integer id) {
        AlertEventResponse event = alertEventService.getAlertEventById(id);
        if (event == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Alert event not found"));
        }
        MergeResultResponse response = duplicateAlertMerger.performMerge(
                event.getCustomerId(), event.getRuleId(), id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}