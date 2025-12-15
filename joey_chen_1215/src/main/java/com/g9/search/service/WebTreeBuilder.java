package com.g9.search.service;

import com.g9.search.client.GoogleSearchClient;
import com.g9.search.model.Keyword;
import com.g9.search.model.WebNode;
import com.g9.search.model.WebPage;
import com.g9.search.model.WebTree;
import com.g9.search.util.HTMLHandler;
import com.g9.search.util.ScoreCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class WebTreeBuilder {

    private static final int MAX_DEPTH = 3;
    private static final int MAX_CHILDREN_PER_PAGE = 5; // 每頁最多抓幾個子頁

    private final GoogleSearchClient googleClient;
    private final HTMLHandler htmlHandler;
    private final ScoreCalculator scoreCalculator;

    // 建多棵樹：每個 seed URL 一棵
    public List<WebTree> buildTrees(List<String> seedUrls, List<Keyword> keywords, String lang, double relevanceWeight) {
        List<WebTree> trees = new ArrayList<>();
        for (String seed : seedUrls) {
            WebTree t = buildSingleTree(seed, keywords, lang, relevanceWeight);
            if (t != null) trees.add(t);
        }
        return trees;
    }

    private WebTree buildSingleTree(String seedUrl, List<Keyword> keywords, String lang, double relevanceWeight) {
        String seedDomain = extractDomain(seedUrl);
        if (seedDomain == null) return null;

        Set<String> visited = new HashSet<>();
        WebNode root = buildNodeRecursive(seedUrl, seedDomain, 1, visited, keywords, lang, relevanceWeight);
        if (root == null) return null;

        WebTree tree = new WebTree(root);
        tree.computePostOrderScores(); // 聚合（子→父）
        return tree;
    }

    private WebNode buildNodeRecursive(
            String url, String seedDomain, int depth, Set<String> visited,
            List<Keyword> keywords, String lang, double relevanceWeight
    ) {
        if (url == null || visited.contains(url) || depth > MAX_DEPTH) return null;
        visited.add(url);

        // 1) 抓 HTML
        String html = googleClient.fetchPageContent(url, lang);
        if (html == null || html.isEmpty()) return null;

        // 2) 抽 title / text
        String title = htmlHandler.extractTitle(html);
        if (title == null || title.isBlank()) title = url;

        String text = htmlHandler.extractText(html);
        if (text == null) text = "";

        // 3) 建 WebPage + 算單頁分數
        WebPage page = new WebPage(url);
        page.setTitle(title);
        page.setContent(text);
        page.setPublishDate(LocalDate.now().minusDays(30)); // 沿用簡化策略
        page.setScore(scoreCalculator, keywords, lang, relevanceWeight);

        WebNode node = new WebNode(page);
        node.setNodeScore(page.getPageScore()); // ✅ 用正確的 getter：getPageScore()

        // 4) 找子連結（同網域、限制數量、往下遞迴）
        List<String> children = extractChildLinks(html, url, seedDomain);
        int count = 0;
        for (String childUrl : children) {
            if (count >= MAX_CHILDREN_PER_PAGE) break;
            WebNode childNode = buildNodeRecursive(childUrl, seedDomain, depth + 1, visited, keywords, lang, relevanceWeight);
            if (childNode != null) {
                node.addChild(childNode);
                count++;
            }
        }

        return node;
    }

    // 抽 <a href> + 轉絕對路徑 + 同 domain 過濾
    private List<String> extractChildLinks(String html, String baseUrl, String seedDomain) {
        List<String> links = new ArrayList<>();
        Pattern p = Pattern.compile("<a\\s+[^>]*href=[\"']([^\"'#]+)[\"']", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(html);

        while (m.find()) {
            String href = m.group(1).trim();
            String abs = toAbsoluteUrl(baseUrl, href);
            if (abs == null) continue;

            String d = extractDomain(abs);
            if (d != null && d.equalsIgnoreCase(seedDomain)) {
                links.add(abs);
            }
        }
        return links.stream().distinct().toList();
    }

    private String toAbsoluteUrl(String baseUrl, String href) {
        try {
            URI base = new URI(baseUrl);
            URI resolved = base.resolve(href);
            return resolved.toString();
        } catch (Exception e) {
            return null;
        }
    }

    private String extractDomain(String url) {
        try {
            URI uri = new URI(url);
            String host = uri.getHost();
            if (host == null) return null;
            return host.startsWith("www.") ? host.substring(4) : host;
        } catch (Exception e) {
            return null;
        }
    }
}
