package com.g9.search.controller;

import com.g9.search.model.SearchResultResponse;
import com.g9.search.service.Facade;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Allow frontend access
@RequiredArgsConstructor
public class SearchController {

    private final Facade facade;

    @GetMapping("/search")
    public SearchResultResponse search(@RequestParam String keyword,
            @RequestParam(defaultValue = "zh-TW") String lang,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "0.6") double weight) {
        return facade.searchAndSummarize(keyword, lang, limit, weight);
    }
}
