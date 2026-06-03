package com.example.alertnoisereduction.controller;

import com.example.alertnoisereduction.dto.response.AlertExplanationResponse;
import com.example.alertnoisereduction.dto.response.ApiResponse;
import com.example.alertnoisereduction.service.AlertExplanationGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/explanations")
@RequiredArgsConstructor
public class ExplanationController {

    private final AlertExplanationGenerator alertExplanationGenerator;

    @GetMapping("/event/{id}")
    public ResponseEntity<ApiResponse<AlertExplanationResponse>> getExplanation(@PathVariable Integer id) {
        AlertExplanationResponse explanation = alertExplanationGenerator.getExplanation(id);
        if (explanation == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Explanation not found"));
        }
        return ResponseEntity.ok(ApiResponse.success(explanation));
    }

    @GetMapping("/event/{id}/full")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getExplanationWithEvent(@PathVariable Integer id) {
        Map<String, Object> result = alertExplanationGenerator.getExplanationWithEvent(id);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Explanation not found"));
        }
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping("/generate/decline")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateDeclineExplanation(
            @RequestParam Integer eventId,
            @RequestParam Double currentValue,
            @RequestParam Double previousValue,
            @RequestParam Double thresholdRate,
            @RequestParam(defaultValue = "7") Integer windowDays) {
        Map<String, Object> result = alertExplanationGenerator.generateForDeclineEvent(
                eventId, currentValue, previousValue, thresholdRate, windowDays);
        if (!(Boolean) result.get("success")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error((String) result.get("error")));
        }
        return ResponseEntity.ok(ApiResponse.success("Explanation generated successfully", result));
    }

    @PostMapping("/generate/absolute")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateAbsoluteExplanation(
            @RequestParam Integer eventId,
            @RequestParam Double hitValue,
            @RequestParam Double threshold) {
        Map<String, Object> result = alertExplanationGenerator.generateForAbsoluteThresholdEvent(eventId, hitValue, threshold);
        if (!(Boolean) result.get("success")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error((String) result.get("error")));
        }
        return ResponseEntity.ok(ApiResponse.success("Explanation generated successfully", result));
    }
}