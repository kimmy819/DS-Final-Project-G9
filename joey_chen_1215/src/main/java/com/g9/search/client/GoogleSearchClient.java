package com.g9.search.client;

import com.g9.search.model.SearchResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

import org.jsoup.Jsoup;

@Component
public class GoogleSearchClient {

    @org.springframework.beans.factory.annotation.Value("${g9.search.serpapi-key}")
    private String serpApiKey;

    /**
     * ✅ Test mode change:
     * - Keep News search (tbm=nws)
     * - REMOVE time restriction (tbs=qdr:m) to increase returned results for testing
     */
    private static final String SERPAPI_URL_TEMPLATE =
            "https://serpapi.com/search.json?engine=google&tbm=nws&gl=%s&hl=%s&q=%s&num=%d&api_key=%s";

    @SuppressWarnings("null")
    public List<SearchResult> fetchSearchResults(String keyword, String lang, int limit) {
        List<SearchResult> results = new ArrayList<>();
        try {
            RestTemplate restTemplate = new RestTemplate();

            // Determine params based on lang
            String gl = "us";
            String hl = "en";
            if ("zh-TW".equalsIgnoreCase(lang)) {
                gl = "tw";
                hl = "zh-TW";
            }

            // Request slightly more than limit to account for filtering (social media etc.)
            int fetchCount = Math.min(100, limit + 10);

            String url = String.format(
                    SERPAPI_URL_TEMPLATE,
                    gl,
                    hl,
                    keyword.replace(" ", "+"),
                    fetchCount,
                    serpApiKey
            );

            String jsonResponse = restTemplate.getForObject(url, String.class);

            if (jsonResponse != null) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(jsonResponse);

                JsonNode organicResults = root.path("organic_results");
                if (organicResults.isMissingNode() || organicResults.isEmpty()) {
                    organicResults = root.path("news_results");
                }

                if (organicResults.isArray()) {
                    for (JsonNode node : organicResults) {
                        if (results.size() >= limit) break;

                        String link = node.path("link").asText("");
                        String title = node.path("title").asText("");
                        String snippet = node.path("snippet").asText("");
                        String date = node.path("date").asText("");

                        // 1. Basic Validation
                        if (link.isEmpty() || link.contains("google.com") || link.contains("serpapi.com")) {
                            continue;
                        }

                        // 2. Social Media Blacklist
                        if (isSocialMedia(link)) {
                            continue;
                        }

                        SearchResult result = SearchResult.builder()
                                .url(link)
                                .title(title.isEmpty() ? null : title)
                                .snippet(snippet)
                                .date(date)
                                .score(0.0)
                                .rank(results.size() + 1)
                                .build();

                        results.add(result);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("SerpApi call failed: " + e.getMessage());
        }

        // Fallback
        if (results.isEmpty()) {
            results.add(SearchResult.builder()
                    .url("https://en.wikipedia.org/wiki/" + keyword.replace(" ", "_"))
                    .title(keyword + " - Wikipedia")
                    .snippet("Fallback result for " + keyword)
                    .rank(1)
                    .build());
        }

        return results;
    }

    private boolean isSocialMedia(String url) {
        String lower = url.toLowerCase();
        return lower.contains("facebook.com") ||
                lower.contains("twitter.com") ||
                lower.contains("x.com") ||
                lower.contains("instagram.com") ||
                lower.contains("linkedin.com") ||
                lower.contains("pinterest.com") ||
                lower.contains("tiktok.com") ||
                lower.contains("reddit.com") ||
                lower.contains("quora.com");
    }

    public String fetchPageContent(String url, String lang) {
        try {
            String acceptLang = "zh-TW".equalsIgnoreCase(lang)
                    ? "zh-TW,zh;q=0.9,en;q=0.8"
                    : "en-US,en;q=0.9,zh-TW;q=0.8";

            return Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                            "AppleWebKit/537.36 (KHTML, like Gecko) " +
                            "Chrome/120.0.0.0 Safari/537.36")
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8")
                    .header("Accept-Language", acceptLang)
                    .timeout(10000)
                    .get()
                    .html();
        } catch (Exception e) {
            System.err.println("Failed to fetch content for " + url + ": " + e.getMessage());
            return "<html><body><h1>Error fetching content</h1><p>" + e.getMessage() + "</p></body></html>";
        }
    }
}
