package com.g9.search.controller;

import com.g9.search.model.SearchResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/export")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ExportController {

    // Ideally, we shouldn't re-run search for export, but cache it or accept
    // results.
    // However, for stateless simplicity, we might ask client to send data or
    // re-search?
    // User flow: Search -> View -> Click Export. Current architecture is stateless.
    // Option A: Re-search (slow, distinct results).
    // Option B: Post data back (large payload).
    // Option C: Return JSON with export functionality on Frontend (e.g. Blob).

    // DECISION: To avoid complexity, I will implement "frontend-side export" for
    // now as planned in implementation_plan?
    // Wait, plan said "ExportController ... Endpoint ... Convert current results".
    // Since backend is stateless, unless we cache, we can't "convert current
    // results".
    // Let's implement a "Download" endpoint that takes the JSON body from frontend
    // and converts to CSV. This keeps strict separation.

    @PostMapping("/csv")
    public ResponseEntity<byte[]> exportCsv(@RequestBody List<SearchResult> results) {
        StringBuilder csv = new StringBuilder();
        csv.append("Rank,Title,Score,URL,Snippet\n");
        for (SearchResult r : results) {
            csv.append(r.getRank()).append(",");
            csv.append(escapeSpecialCharacters(r.getTitle())).append(",");
            csv.append(r.getScore()).append(",");
            csv.append(escapeSpecialCharacters(r.getUrl())).append(",");
            csv.append(escapeSpecialCharacters(r.getSnippet())).append("\n");
        }

        byte[] content = csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"results.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(content);
    }

    private String escapeSpecialCharacters(String data) {
        if (data == null)
            return "";
        String escapedData = data.replaceAll("\\R", " ");
        if (data.contains(",") || data.contains("\"") || data.contains("'")) {
            data = data.replace("\"", "\"\"");
            escapedData = "\"" + data + "\"";
        }
        return escapedData;
    }
}
