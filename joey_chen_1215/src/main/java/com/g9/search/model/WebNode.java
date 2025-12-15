package com.g9.search.model;

import java.util.ArrayList;
import java.util.List;

public class WebNode {

    private final WebPage page;
    private final List<WebNode> children = new ArrayList<>();

    // 這個分數應該是「該頁 + 子頁聚合後」的 node score
    private double nodeScore = 0.0;

    public WebNode(WebPage page) {
        this.page = page;
    }

    public WebPage getPage() {
        return page;
    }

    public List<WebNode> getChildren() {
        return children;
    }

    public double getNodeScore() {
        return nodeScore;
    }

    public void setNodeScore(double nodeScore) {
        this.nodeScore = nodeScore;
    }

    public void addChild(WebNode child) {
        if (child != null) {
            children.add(child);
        }
    }

    /**
     * 如果你原本有「子頁分數回加到父頁」的規則，通常會在 post-order traversal 時被呼叫。
     * 這裡提供一個保守版本：nodeScore += sum(children.nodeScore)
     * （若你已有自己的計分方式，可以保留自己的，這個方法只要存在即可）
     */
    public void computeNodeScore() {
        double sum = nodeScore;
        for (WebNode c : children) {
            sum += c.getNodeScore();
        }
        nodeScore = sum;
    }

    // =========================
    // ✅ Debug: 印 Tree 用（方法一）
    // =========================
    public void printTree(String indent) {
        String url = (page == null || page.getUrl() == null) ? "(null)" : page.getUrl();
        System.out.println(indent + "- " + url + " | nodeScore=" + String.format("%.2f", nodeScore));

        for (WebNode child : children) {
            child.printTree(indent + "  ");
        }
    }
}
