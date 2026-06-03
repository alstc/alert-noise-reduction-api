package com.example.alertnoisereduction.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class UsageMetricBatchCreateRequest {
    
    @NotEmpty(message = "指标列表不能为空")
    @Valid
    private List<UsageMetricCreateRequest> metrics;
}