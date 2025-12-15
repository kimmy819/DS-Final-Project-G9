package com.g9.search.service;

import com.g9.search.model.Keyword;
import com.g9.search.model.SearchResult;
import com.g9.search.model.SearchResultResponse;
import com.g9.search.model.WebTree;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class Facade {

    private final SearchService searchService;
    private final Ranker ranker;

    public SearchResultResponse searchAndSummarize(
            String keyword,
            String lang,
            int limit,
            double weight
    ) {

        // 1️⃣ 先用原本 SearchService 拿 seed results
        SearchResultResponse response =
                searchService.search(keyword, lang, limit, weight);

        List<SearchResult> results = response.getResults();
        if (results == null || results.isEmpty()) {
            return response;
        }

        // 2️⃣ 建立 keyword list
        List<Keyword> keywords = new ArrayList<>();
        keywords.add(new Keyword(keyword, 1.0));
        for (String w : keyword.split("\\s+")) {
            if (!w.equalsIgnoreCase(keyword)) {
                keywords.add(new Keyword(w, 0.5));
            }
        }

        // 3️⃣ 抽出 seed URLs
        List<String> seedUrls = results.stream()
                .map(SearchResult::getUrl)
                .collect(Collectors.toList());

        // 4️⃣ 用 Ranker 建 WebTree
        List<WebTree> trees =
                ranker.rankTrees(seedUrls, keywords, lang, weight);

        // =========================
        // ✅ Debug：console 印 Tree（最多 3 棵）
        // =========================
        int debugPrintCount = Math.min(3, trees.size());
        for (int i = 0; i < debugPrintCount; i++) {
            System.out.println("===== TREE #" + (i + 1) + " START =====");
            trees.get(i).printTree();
            System.out.println("===== TREE #" + (i + 1) + " END =====");
        }

        // 5️⃣ 建立 url → tree root score 對照表
        Map<String, Double> treeScoreMap =
                trees.stream().collect(Collectors.toMap(
                        t -> t.getRoot().getPage().getUrl(),
                        t -> t.getRoot().getNodeScore()
                ));

        // 6️⃣ 用 Tree 分數覆蓋單頁分數
        for (SearchResult r : results) {
            Double treeScore = treeScoreMap.get(r.getUrl());
            if (treeScore != null) {
                r.setScore(treeScore);
            }
        }

        // 7️⃣ 依 Tree 分數重新排序
        results.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));

        // 8️⃣ 重新設定 rank
        for (int i = 0; i < results.size(); i++) {
            results.get(i).setRank(i + 1);
        }

        response.setResults(results);
        return response;
    }
}
