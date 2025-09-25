package utils;

/**
 * Metrics class to track algorithm performance statistics.
 * Tracks comparisons, copies, swaps, allocations, and maximum recursion depth.
 */
public class Metrics {
    public long comparisons = 0;
    public long copies = 0;
    public long swaps = 0;
    public long allocations = 0;
    public int maxDepth = 0;
    
    private int currentDepth = 0;
    
    /**
     * Reset all metrics to zero.
     */
    public void reset() {
        comparisons = 0;
        copies = 0;
        swaps = 0;
        allocations = 0;
        maxDepth = 0;
        currentDepth = 0;
    }
    
    /**
     * Update the current recursion depth and track maximum depth.
     * @param depth the new current depth
     */
    public void updateDepth(int depth) {
        currentDepth = depth;
        maxDepth = Math.max(maxDepth, currentDepth);
    }
    
    /**
     * Enter a recursive call - increment current depth.
     */
    public void enterRecursion() {
        currentDepth++;
        maxDepth = Math.max(maxDepth, currentDepth);
    }
    
    /**
     * Exit a recursive call - decrement current depth.
     */
    public void exitRecursion() {
        currentDepth = Math.max(0, currentDepth - 1);
    }
    
    /**
     * Add a comparison operation.
     */
    public void addComparison() {
        comparisons++;
    }
    
    /**
     * Add multiple comparison operations.
     * @param count number of comparisons
     */
    public void addComparisons(int count) {
        comparisons += count;
    }
    
    /**
     * Add a copy operation.
     */
    public void addCopy() {
        copies++;
    }
    
    /**
     * Add multiple copy operations.
     * @param count number of copies
     */
    public void addCopies(int count) {
        copies += count;
    }
    
    /**
     * Add a swap operation.
     */
    public void addSwap() {
        swaps++;
    }
    
    /**
     * Add multiple swap operations.
     * @param count number of swaps
     */
    public void addSwaps(int count) {
        swaps += count;
    }
    
    /**
     * Add an allocation operation.
     */
    public void addAllocation() {
        allocations++;
    }
    
    /**
     * Add multiple allocation operations.
     * @param count number of allocations
     */
    public void addAllocations(int count) {
        allocations += count;
    }
    
    /**
     * Get a CSV-friendly string representation of metrics.
     * @return comma-separated values
     */
    public String toCSVString() {
        return String.format("%d,%d,%d,%d,%d", 
            maxDepth, comparisons, copies, swaps, allocations);
    }
    
    @Override
    public String toString() {
        return String.format("Metrics{comparisons=%d, copies=%d, swaps=%d, allocations=%d, maxDepth=%d}", 
            comparisons, copies, swaps, allocations, maxDepth);
    }
}

