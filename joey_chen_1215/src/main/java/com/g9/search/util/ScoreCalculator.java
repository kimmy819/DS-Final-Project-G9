package com.g9.search.util;

import com.g9.search.model.Keyword;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class ScoreCalculator {

    public static final double RELEVANCE_WEIGHT = 0.6;
    public static final double QUALITY_WEIGHT = 0.4;

    public double calculateScore(String title, String content, String url, LocalDate publishDate,
            List<Keyword> keywords, String lang) {
        double relevanceScore = calculateRelevance(title, content, keywords);
        double qualityScore = calculateQuality(content, url, publishDate, title, lang);

        double total = (relevanceScore * RELEVANCE_WEIGHT) + (qualityScore * QUALITY_WEIGHT);
        double penalties = calculatePenalties(content, url);

        return Math.max(0, total + penalties);
    }

    public double calculateRelevance(String title, String content, List<Keyword> keywords) {
        double score = 0;
        String contentLower = content.toLowerCase();
        String titleLower = title.toLowerCase();

        // 1. TF-IDF (Approx)
        double tfScore = 0;
        for (Keyword k : keywords) {
            if (contentLower.contains(k.getWord().toLowerCase())) {
                tfScore += 10;
            }
        }
        score += Math.min(40, tfScore);

        // 2. Title Match
        boolean exactTitle = false;
        for (Keyword k : keywords) {
            if (titleLower.equals(k.getWord().toLowerCase())) {
                score += 25;
                exactTitle = true;
                break;
            }
        }
        if (!exactTitle) {
            for (Keyword k : keywords) {
                if (titleLower.contains(k.getWord().toLowerCase())) {
                    score += 15;
                    break;
                }
            }
        }

        // 3. Keyword Frequency
        int totalFreq = 0;
        for (Keyword k : keywords) {
            int count = (contentLower.length() - contentLower.replace(k.getWord().toLowerCase(), "").length())
                    / k.getWord().length();
            totalFreq += count;
        }
        score += Math.min(20, totalFreq * 2);

        // 4. Position
        int minIndex = Integer.MAX_VALUE;
        for (Keyword k : keywords) {
            int idx = contentLower.indexOf(k.getWord().toLowerCase());
            if (idx != -1 && idx < minIndex) {
                minIndex = idx;
            }
        }
        if (minIndex < 500)
            score += 15;
        else if (minIndex < 1000)
            score += 10;

        return Math.min(100, score);
    }

    public double calculateQuality(String content, String url, LocalDate publishDate, String title, String lang) {
        double score = 0;
        String urlLower = url.toLowerCase();

        // 1. Content Depth
        int wordCount = content.split("\\s+").length;
        if (wordCount > 3000)
            score += 15;
        else
            score += (wordCount / 3000.0) * 15;

        // 2. Content Richness
        if (content.contains("http") || content.contains("doi.org"))
            score += 7;
        if (content.contains("\"") || content.contains(":"))
            score += 5;

        // 3. Website Credibility & Source Boosting
        if (urlLower.contains(".gov") || urlLower.contains(".edu")) {
            score += 15;
        }
        // News Boost
        else if (urlLower.contains("bbc.com") ||
                urlLower.contains("cnn.com") ||
                urlLower.contains("theguardian.com") ||
                urlLower.contains("reuters.com") ||
                urlLower.contains("nytimes.com") ||
                urlLower.contains("bloomberg.com") ||
                urlLower.contains("wsj.com") ||
                urlLower.contains("udn.com") || // Taiwan UDN
                urlLower.contains("cna.com.tw") // Taiwan CNA
        ) {
            score += 20; // High boost for reputable news
        } else if (url.startsWith("https")) {
            score += 5;
        }

        // 3.5 Language Match Boost
        if ("zh-TW".equalsIgnoreCase(lang)) {
            if (urlLower.contains(".tw") || urlLower.contains(".hk") || urlLower.contains("zh")) {
                score += 10;
            }
        } else {
            // English preference
            if (!urlLower.contains(".tw") && !urlLower.contains(".cn") && !urlLower.contains(".hk")) {
                score += 5;
            }
        }

        // 4. Timeliness
        if (publishDate != null) {
            long daysAgo = ChronoUnit.DAYS.between(publishDate, LocalDate.now());
            if (daysAgo <= 2)
                score += 25; // Super fresh
            else if (daysAgo <= 7)
                score += 20;
            else if (daysAgo <= 30)
                score += 15;
            else if (daysAgo <= 90)
                score += 5;
        }

        // 5. Readability
        if (title.length() > 10 && title.length() < 80)
            score += 5;

        return Math.min(100, score);
    }

    public double calculatePenalties(String content, String url) {
        double penalty = 0;
        String contentLower = content.toLowerCase();

        if (contentLower.contains("as an ai language model"))
            penalty -= 20;

        // Block List
        if (url.contains("wikipedia.org"))
            penalty -= 10;

        return penalty;
    }
}
