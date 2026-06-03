package com.example.alertnoisereduction.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class MergeCheckResponse {
    
    private Boolean isMergeCandidate;
    private List<Integer> existingEventIds;
}