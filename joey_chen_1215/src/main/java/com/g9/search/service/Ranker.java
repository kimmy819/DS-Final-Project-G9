package com.g9.search.service;

import com.g9.search.model.Keyword;
import com.g9.search.model.WebTree;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
@RequiredArgsConstructor
public class Ranker {

    private final WebTreeBuilder treeBuilder;

    /**
     * Build WebTrees from seed URLs and rank them by root node score.
     */
    public List<WebTree> rankTrees(
            List<String> seedUrls,
            List<Keyword> keywords,
            String lang,
            double relevanceWeight
    ) {
        // 明確型別：List<WebTree>
        List<WebTree> trees = treeBuilder.buildTrees(seedUrls, keywords, lang, relevanceWeight);

        // 明確指定 lambda 參數型別，避免被推斷成 Object
        trees.sort(
                Comparator.comparingDouble(
                        (WebTree t) -> t.getRoot().getNodeScore()
                ).reversed()
        );

        return trees;
    }
}
