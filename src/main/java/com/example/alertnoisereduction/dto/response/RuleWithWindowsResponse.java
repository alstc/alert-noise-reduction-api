package com.example.alertnoisereduction.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class RuleWithWindowsResponse {
    
    private AlertRuleResponse rule;
    private List<SuppressWindowResponse> suppressWindows;
}