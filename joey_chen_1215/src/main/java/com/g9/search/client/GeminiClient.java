package com.g9.search.client;

import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class GeminiClient {

    public String summarizeTopResults(List<String> topContents, String keyword, String lang) {
        if (topContents == null || topContents.isEmpty()) {
            return "zh-TW".equalsIgnoreCase(lang) ? "無法產生摘要：沒有足夠的內容分析數據流。"
                    : "Unable to generate summary: Insufficient data streams.";
        }

        StringBuilder summary = new StringBuilder();
        summary.append(
                "zh-TW".equalsIgnoreCase(lang) ? "🤖 AI 智能摘要 (Zeta 版)\n\n" : "🤖 AI Smart Summary (Zeta Ver)\n\n");
        if ("zh-TW".equalsIgnoreCase(lang)) {
            summary.append("根據最新的繁體中文新聞報導，為您整理關於 " + keyword + " 的核心重點：\n\n");
        } else {
            summary.append("Based on the latest news reports, here are the core highlights for " + keyword + ":\n\n");
        }

        List<String> extractedSentences = new ArrayList<>();

        // 1. Split all content into sentences
        for (String content : topContents) {
            extractedSentences.addAll(splitIntoSentences(content));
        }

        // 2. Score and Filter Sentences
        List<String> topSentences = extractedSentences.stream()
                .filter(s -> isValidSentence(s, keyword))
                .sorted((s1, s2) -> Double.compare(scoreSentence(s2, keyword), scoreSentence(s1, keyword)))
                .limit(5) // Get top 5
                .distinct()
                .collect(Collectors.toList());

        if (topSentences.isEmpty()) {
            summary.append("• 暫無可用的深入分析，請參考搜尋結果標題。\n\n");
        } else {
            for (String s : topSentences) {
                summary.append("• ").append(s).append("\n\n");
            }
        }

        summary.append("\n💡 綜合分析：\n");
        summary.append("以上是針對「" + keyword + "」的最新新聞彙整。系統已過濾無效廣告與導航資訊，為您呈現最相關的片段。");

        return summary.toString();
    }

    // Overload for backward compatibility
    public String summarizeTopResults(List<String> topContents) {
        return summarizeTopResults(topContents, "", "zh-TW");
    }

    private List<String> splitIntoSentences(String text) {
        List<String> sentences = new ArrayList<>();
        // Split by full stop, question mark, exclamation mark (Chinese and English)
        String[] parts = text.split("[。！？.!?]+");
        for (String part : parts) {
            sentences.add(part.trim());
        }
        return sentences;
    }

    private boolean isValidSentence(String text, String keyword) {
        String lower = text.toLowerCase();
        if (text.length() < 15 || text.length() > 200)
            return false;

        // Blacklist patterns (junk)
        if (lower.contains("cookie") || lower.contains("copyright") || lower.contains("rights reserved")
                || lower.contains("login") || lower.contains("sign up") || lower.contains("follow us")
                || lower.contains("facebook") || lower.contains("instagram") || lower.contains("privacy policy")
                || lower.contains("subscribe") || lower.contains("訂閱") || lower.contains("版權所有")
                || lower.contains("error fetching") || lower.contains("使用相關技術") || lower.contains("立刻加入")) {
            return false;
        }

        // Must contain keyword to be relevant "Systematic Integration"
        // Or if keyword is empty, just quality check
        if (!keyword.isEmpty() && !lower.contains(keyword.toLowerCase())) {
            return false;
        }

        return true;
    }

    private double scoreSentence(String text, String keyword) {
        double score = 0;
        String lower = text.toLowerCase();

        // Length score (sweet spot 30-100)
        if (text.length() >= 30 && text.length() <= 100)
            score += 5;

        // Keyword Match (Already filtered, but boost exact match)
        if (lower.contains(keyword.toLowerCase()))
            score += 10;

        // Specificity (contains numbers often means facts)
        if (text.matches(".*\\d.*"))
            score += 2;

        // Negative for navigational words
        if (lower.contains("click") || lower.contains("read more") || lower.contains("點擊"))
            score -= 5;

        return score;
    }
}
