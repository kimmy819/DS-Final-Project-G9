package com.g9.search.model;

import com.g9.search.util.ScoreCalculator;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class WebPage {
    private String url;
    private String title;
    private String content;
    private LocalDate publishDate;

    private double pageScore; // 單頁分數（未聚合）
    private double relevanceScore;
    private double qualityScore;

    public WebPage(String url) {
        this.url = url;
    }

    public void setScore(ScoreCalculator sc, List<Keyword> keywords, String lang, double relevanceWeight) {
        double qWeight = 1.0 - relevanceWeight;

        double r = sc.calculateRelevance(title == null ? "" : title, content == null ? "" : content, keywords);
        double q = sc.calculateQuality(content == null ? "" : content, url, publishDate, title == null ? "" : title, lang);
        double p = sc.calculatePenalties(content == null ? "" : content, url);

        double total = (r * relevanceWeight) + (q * qWeight) + p;
        total = Math.max(0, total);

        this.pageScore = total;
        this.relevanceScore = r;
        this.qualityScore = q;
    }
}
