package com.g9.search.util;

import com.g9.search.model.Node;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class HTMLHandler {

    public Document parse(String html) {
        return Jsoup.parse(html);
    }

    public String extractText(String html) {
        if (html == null || html.isEmpty())
            return "";
        Document doc = Jsoup.parse(html);
        return cleanContent(doc);
    }

    public String extractTitle(String html) {
        if (html == null || html.isEmpty())
            return "";
        Document doc = Jsoup.parse(html);
        return doc.title();
    }

    public String cleanContent(Document doc) {
        // Aggressive removal of non-content elements
        doc.select("script, style, nav, header, footer, aside, meta, iframe, object, embed, form, noscript").remove();

        // Remove common junk classes/ids
        doc.select(
                ".menu, .nav, .navigation, .footer, .header, .sidebar, .ads, .cookie, .banner, .login-modal, .signup, .comments")
                .remove();
        doc.select("#menu, #nav, #navigation, #footer, #header, #sidebar, #ads, #cookie, #banner").remove();

        // Remove links that are likely navigation
        for (Element a : doc.select("a")) {
            String txt = a.text().toLowerCase();
            if (txt.contains("login") || txt.contains("sign up") || txt.contains("read more") || txt.contains("menu")
                    || txt.length() < 3) {
                a.remove();
            }
        }

        return doc.body().text();
    }

    public int countKeywordFrequency(String text, String keyword) {
        if (text == null || keyword == null || keyword.isEmpty())
            return 0;

        int count = 0;
        Pattern p = Pattern.compile(Pattern.quote(keyword), Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(text);
        while (m.find()) {
            count++;
        }
        return count;
    }

    public void extractLinks(Node parent, String html) {
        Document doc = Jsoup.parse(html, parent.getUrl());
        Elements links = doc.select("a[href]");
        for (Element link : links) {
            String url = link.attr("abs:href");
            String title = link.text();
            if (!url.isEmpty()) {
                parent.addChild(new Node(url, title.isEmpty() ? url : title));
            }
        }
    }
}
