package com.g9.search.service;

import com.g9.search.client.GeminiClient;
import com.g9.search.client.GoogleSearchClient;
import com.g9.search.model.*;
import com.g9.search.util.HTMLHandler;
import com.g9.search.util.ScoreCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final GoogleSearchClient googleClient;
    private final GeminiClient geminiClient;
    private final ScoreCalculator scoreCalculator;
    private final HTMLHandler htmlHandler;

    public SearchResultResponse search(String keyword, String lang, int limit, double weight) {
        long startTime = System.currentTimeMillis();

        // 1. Fetch Rich Results (Titles, URLs, Snippets)
        List<SearchResult> searchResults = googleClient.fetchSearchResults(keyword, lang, limit);

        List<String> topContentForSummary = new ArrayList<>();
        List<Keyword> keywords = new ArrayList<>();
        keywords.add(new Keyword(keyword, 1.0));
        // Split keyword for partial matches
        for (String w : keyword.split("\\s+")) {
            if (!w.equalsIgnoreCase(keyword))
                keywords.add(new Keyword(w, 0.5));
        }

        // 2. Process each result
        for (SearchResult result : searchResults) {
            String url = result.getUrl();

            // Fetch real content
            String html = googleClient.fetchPageContent(url, lang);
            String cleanText = htmlHandler.extractText(html);

            // Resolve Title: Metadata -> Scraped HTML Title -> URL
            String finalTitle = result.getTitle();
            if (finalTitle == null || finalTitle.trim().isEmpty()) {
                finalTitle = htmlHandler.extractTitle(html);
            }
            if (finalTitle == null || finalTitle.trim().isEmpty()) {
                finalTitle = url; // Last resort
            }
            result.setTitle(finalTitle);

            // Calculate Score
            LocalDate pubDate = null;
            if (result.getDate() != null && !result.getDate().isEmpty()) {
                // Try simple parsing or heuristic (e.g. "2 hours ago" -> today)
                // For simplicity, if we have a date string, we treat it as recent (today) for
                // scoring boost
                pubDate = LocalDate.now();
            } else {
                pubDate = LocalDate.now().minusDays(30); // Default to older if no date
            }
            double relevanceScore = scoreCalculator.calculateRelevance(finalTitle, cleanText, keywords);
            double qualityScore = scoreCalculator.calculateQuality(cleanText, url, pubDate, finalTitle, lang);
            double penalties = scoreCalculator.calculatePenalties(cleanText, url);

            // Use Dynamic Weighting
            // Ensure qualityWeight = 1.0 - weight
            double qualityWeight = 1.0 - weight;

            double totalScore = (relevanceScore * weight) + (qualityScore * qualityWeight) + penalties;
            totalScore = Math.max(0, totalScore);

            result.setScore(totalScore);
            result.setRelevanceScore(relevanceScore);
            result.setQualityScore(qualityScore);

            // Refine Snippet
            // If we have strict content, try to find the keyword context
            if (!cleanText.isEmpty() && cleanText.length() > 50) {
                String contextSnippet = extractContextSnippet(cleanText, keyword);
                // Only override if the context snippet is meaningful (contains keyword)
                if (contextSnippet.toLowerCase().contains(keyword.toLowerCase())) {
                    result.setSnippet(contextSnippet);
                }
            }

            if (totalScore > 40)
                topContentForSummary.add(cleanText);
        }

        // 3. Rank (Using Custom Data Structure: MaxHeap)
        // Satisfies Data Structure Course Requirement to use Tree/Heap sort
        Tree maxHeap = new Tree();
        for (SearchResult r : searchResults) {
            maxHeap.insert(r);
        }
        searchResults = maxHeap.sort();

        // Assign ranks
        for (int i = 0; i < searchResults.size(); i++) {
            searchResults.get(i).setRank(i + 1);
        }

        // 4. Summarize
        String summary = geminiClient
                .summarizeTopResults(topContentForSummary.stream().limit(5).collect(Collectors.toList()), keyword,
                        lang);

        long duration = System.currentTimeMillis() - startTime;

        // 5. Calculate Metrics
        double avgScore = searchResults.stream().mapToDouble(SearchResult::getScore).average().orElse(0.0);
        double maxScore = searchResults.stream().mapToDouble(SearchResult::getScore).max().orElse(0.0);

        // 5-point interval distribution (0-5, 6-10, ... 96-100)
        java.util.Map<String, Integer> distribution = new java.util.LinkedHashMap<>();
        for (int i = 0; i < 100; i += 5) {
            int end = i + 5;
            String key = (i + 1) + "-" + end;
            if (i == 0)
                key = "0-5";
            distribution.put(key, 0);
        }

        for (SearchResult r : searchResults) {
            double s = r.getScore();
            // Determine bucket
            int bucketStart = (int) (s / 5) * 5;
            if (bucketStart >= 100)
                bucketStart = 95; // Cap at max bucket

            int end = bucketStart + 5;
            String key = (bucketStart + 1) + "-" + end;
            if (bucketStart == 0)
                key = "0-5";

            distribution.put(key, distribution.getOrDefault(key, 0) + 1);
        }

        return SearchResultResponse.builder()
                .queryKeyword(keyword)
                .timestamp(java.time.LocalDateTime.now())
                .results(searchResults)
                .topSummary(summary)
                .executionTimeMs(duration)
                .totalResults(searchResults.size())
                .averageScore(avgScore)
                .maxScore(maxScore)
                .successCount(searchResults.size())
                .scoreDistribution(distribution)
                .status("SUCCESS")
                .build();
    }

    private String extractContextSnippet(String text, String keyword) {
        String lowerText = text.toLowerCase();
        int idx = lowerText.indexOf(keyword.toLowerCase());
        if (idx != -1) {
            int start = Math.max(0, idx - 80);
            int end = Math.min(text.length(), idx + 150);
            return "..." + text.substring(start, end).replace("\n", " ").trim() + "...";
        }
        return text.length() > 200 ? text.substring(0, 200) + "..." : text;
    }
}
