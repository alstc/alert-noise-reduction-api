package com.example.alertnoisereduction.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class MergeResultResponse {
    
    private Boolean merged;
    private String reason;
    private Integer mergedCount;
    private List<Integer> suppressedEventIds;
    private Integer newEventId;
    private Double mergedValueAverage;
}