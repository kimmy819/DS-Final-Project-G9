package com.g9.search.model;

public class WebTree {

    private final WebNode root;

    public WebTree(WebNode root) {
        this.root = root;
    }

    public WebNode getRoot() {
        return root;
    }

    /**
     * ✅ post-order：先算子，再回加父（你作業文件要的那種）
     */
    public void computePostOrderScores() {
        postOrder(root);
    }

    private void postOrder(WebNode node) {
        if (node == null) return;

        for (WebNode c : node.getChildren()) {
            postOrder(c);
        }
        node.computeNodeScore();
    }

    // =========================
    // ✅ Debug: 印 Tree 用（方法一）
    // =========================
    public void printTree() {
        if (root == null) {
            System.out.println("(empty tree)");
            return;
        }
        root.printTree("");
    }
}
