package com.g9.search.model;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class SearchResultResponse {
    private String queryKeyword;
    private LocalDateTime timestamp;
    private List<SearchResult> results;
    private String topSummary;
    private long executionTimeMs;
    private int totalResults;
    private double averageScore;
    private double maxScore;
    private int successCount;
    private Map<String, Integer> scoreDistribution; // e.g. "0-20": 5
    private String status; // "SUCCESS", "FAILED"
    private String errorMessage;
}
