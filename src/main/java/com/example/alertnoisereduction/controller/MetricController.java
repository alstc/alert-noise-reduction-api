package com.example.alertnoisereduction.controller;

import com.example.alertnoisereduction.dto.request.UsageMetricBatchCreateRequest;
import com.example.alertnoisereduction.dto.request.UsageMetricCreateRequest;
import com.example.alertnoisereduction.dto.response.ApiResponse;
import com.example.alertnoisereduction.dto.response.TrendResponse;
import com.example.alertnoisereduction.dto.response.UsageMetricResponse;
import com.example.alertnoisereduction.repository.UsageMetricRepository;
import com.example.alertnoisereduction.service.MetricIngestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/metrics")
@RequiredArgsConstructor
public class MetricController {

    private final MetricIngestionService metricIngestionService;
    private final UsageMetricRepository metricRepository;

    @PostMapping("/")
    public ResponseEntity<ApiResponse<Map<String, Object>>> ingestSingleMetric(
            @Valid @RequestBody UsageMetricCreateRequest request) {
        Map<String, Object> result = metricIngestionService.ingestSingleMetric(request);
        if (!(Boolean) result.get("success")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error((String) result.get("error")));
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Metric ingested successfully", result));
    }

    @PostMapping("/batch")
    public ResponseEntity<ApiResponse<Map<String, Object>>> ingestBatchMetrics(
            @Valid @RequestBody UsageMetricBatchCreateRequest request) {
        Map<String, Object> result = metricIngestionService.ingestBatchMetrics(request);
        if (!(Boolean) result.get("success")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error((String) result.get("error")));
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Metrics ingested successfully", result));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<UsageMetricResponse>>> getCustomerMetrics(
            @PathVariable Integer customerId,
            @RequestParam(required = false) String metricName,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<UsageMetricResponse> metrics = metricIngestionService.getCustomerMetrics(customerId, metricName, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(metrics));
    }

    @GetMapping("/customer/{customerId}/trend")
    public ResponseEntity<ApiResponse<TrendResponse>> calculateTrend(
            @PathVariable Integer customerId,
            @RequestParam String metricName,
            @RequestParam(defaultValue = "7") Integer days) {
        TrendResponse trend = metricIngestionService.calculateTrend(customerId, metricName, days);
        return ResponseEntity.ok(ApiResponse.success(trend));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMetric(@PathVariable Integer id) {
        if (!metricRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Metric not found"));
        }
        metricRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Metric deleted successfully", null));
    }
}