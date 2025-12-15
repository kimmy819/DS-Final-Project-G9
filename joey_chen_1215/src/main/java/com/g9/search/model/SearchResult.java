package com.g9.search.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResult {
    private String title;
    private String url;
    private String snippet;
    private String date; // Display date (e.g. "2 hours ago", "2024-01-01")
    private double score;
    private double relevanceScore;
    private double qualityScore;
    private int rank;
    private Map<String, Integer> keywordFrequencies;
}
