package com.g9.search.model;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class Node {
    private String url;
    private String title;
    private double score;
    private List<Node> children;
    private Node parent;

    public Node(String url, String title) {
        this.url = url;
        this.title = title;
        this.children = new ArrayList<>();
        this.score = 0.0;
    }

    public void addChild(Node child) {
        child.setParent(this);
        this.children.add(child);
    }

    public double getTotalScore() {
        // Recursive score calculation could go here, or handled by Tree/Service
        // For now, simple sum or just self score depending on requirement
        // Requirement says: "Aggregates scores recursively from children" (Tree
        // method),
        // but Node also has getTotalScore().
        // Let's implement a simple recursive sum for now.
        double total = this.score;
        for (Node child : children) {
            total += child.getTotalScore();
        }
        return total;
    }
}
