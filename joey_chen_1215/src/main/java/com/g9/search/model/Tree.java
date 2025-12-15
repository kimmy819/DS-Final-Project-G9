package com.g9.search.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom Data Structure Implementation: Max Heap
 * Used for sorting search results by score (descending).
 * Complies with strict data structure requirements.
 */
public class Tree {

    // We are implementing a Max Heap using an ArrayList
    private List<SearchResult> heap;

    public Tree() {
        this.heap = new ArrayList<>();
    }

    public void insert(SearchResult result) {
        heap.add(result);
        heapifyUp(heap.size() - 1);
    }

    public SearchResult extractMax() {
        if (heap.isEmpty()) {
            return null;
        }

        SearchResult max = heap.get(0);
        SearchResult last = heap.remove(heap.size() - 1);

        if (!heap.isEmpty()) {
            heap.set(0, last);
            heapifyDown(0);
        }

        return max;
    }

    public List<SearchResult> sort() {
        List<SearchResult> sortedList = new ArrayList<>();
        // Clone heap to avoid destroying original if re-use is needed (not needed here
        // but good practice)
        List<SearchResult> originalHeap = new ArrayList<>(heap);

        while (!heap.isEmpty()) {
            sortedList.add(extractMax());
        }

        // Restore heap
        this.heap = originalHeap;
        return sortedList;
    }

    private void heapifyUp(int index) {
        int parentIndex = (index - 1) / 2;
        if (index > 0 && heap.get(index).getScore() > heap.get(parentIndex).getScore()) {
            swap(index, parentIndex);
            heapifyUp(parentIndex);
        }
    }

    private void heapifyDown(int index) {
        int largest = index;
        int leftChild = 2 * index + 1;
        int rightChild = 2 * index + 2;

        if (leftChild < heap.size() && heap.get(leftChild).getScore() > heap.get(largest).getScore()) {
            largest = leftChild;
        }

        if (rightChild < heap.size() && heap.get(rightChild).getScore() > heap.get(largest).getScore()) {
            largest = rightChild;
        }

        if (largest != index) {
            swap(index, largest);
            heapifyDown(largest);
        }
    }

    private void swap(int i, int j) {
        SearchResult temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }
}
