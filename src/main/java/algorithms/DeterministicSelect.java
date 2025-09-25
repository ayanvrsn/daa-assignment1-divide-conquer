package algorithms;

import utils.ArrayUtils;
import utils.Metrics;

import java.util.Arrays;

/**
 * Deterministic Select implementation using Median-of-Medians algorithm.
 * Guarantees O(n) worst-case time complexity for finding the k-th smallest element.
 */
public class DeterministicSelect {
    
    private static final int GROUP_SIZE = 5;
    
    /**
     * Find the k-th smallest element in the array (0-based indexing).
     * @param arr the array to search
     * @param k the index of the element to find (0-based)
     * @param metrics metrics tracker
     * @return the k-th smallest element
     * @throws IllegalArgumentException if k is out of bounds
     */
    public static int select(int[] arr, int k, Metrics metrics) {
        if (arr == null || arr.length == 0) {
            throw new IllegalArgumentException("Array cannot be null or empty");
        }
        if (k < 0 || k >= arr.length) {
            throw new IllegalArgumentException("k must be between 0 and " + (arr.length - 1));
        }
        
        // Create a copy to avoid modifying the original array
        int[] copy = new int[arr.length];
        System.arraycopy(arr, 0, copy, 0, arr.length);
        metrics.addCopies(arr.length);
        metrics.addAllocation();
        
        return select(copy, 0, copy.length - 1, k, metrics);
    }
    
    /**
     * Recursive select implementation.
     * @param arr the array to search
     * @param lo starting index (inclusive)
     * @param hi ending index (inclusive)
     * @param k the index of the element to find
     * @param metrics metrics tracker
     * @return the k-th smallest element
     */
    private static int select(int[] arr, int lo, int hi, int k, Metrics metrics) {
        metrics.enterRecursion();
        
        int n = hi - lo + 1;
        
        // Base case: small array
        if (n <= GROUP_SIZE) {
            Arrays.sort(arr, lo, hi + 1);
            metrics.addComparisons(n * (n - 1) / 2); // Approximate comparison count for insertion sort
            int result = arr[lo + k];
            metrics.exitRecursion();
            return result;
        }
        
        // Find median of medians
        int medianOfMedians = findMedianOfMedians(arr, lo, hi, metrics);
        
        // Partition around median of medians
        int pivotIndex = partition(arr, lo, hi, medianOfMedians, metrics);
        
        // Determine which partition contains the k-th element
        int relativeK = k - (pivotIndex - lo);
        
        int result;
        if (relativeK == 0) {
            // Found the k-th element
            result = arr[pivotIndex];
        } else if (relativeK < 0) {
            // Search in left partition
            result = select(arr, lo, pivotIndex - 1, k, metrics);
        } else {
            // Search in right partition
            result = select(arr, pivotIndex + 1, hi, relativeK, metrics);
        }
        
        metrics.exitRecursion();
        return result;
    }
    
    /**
     * Find the median of medians using groups of 5.
     * @param arr the array
     * @param lo starting index
     * @param hi ending index
     * @param metrics metrics tracker
     * @return the median of medians value
     */
    private static int findMedianOfMedians(int[] arr, int lo, int hi, Metrics metrics) {
        int n = hi - lo + 1;
        int numGroups = (n + GROUP_SIZE - 1) / GROUP_SIZE;
        int[] medians = new int[numGroups];
        metrics.addAllocation();
        
        // Find median of each group
        for (int i = 0; i < numGroups; i++) {
            int groupStart = lo + i * GROUP_SIZE;
            int groupEnd = Math.min(groupStart + GROUP_SIZE - 1, hi);
            
            // Sort group using insertion sort
            ArrayUtils.insertionSort(arr, groupStart, groupEnd + 1, metrics);
            
            // Get median of this group
            int groupSize = groupEnd - groupStart + 1;
            int medianIndex = groupStart + (groupSize - 1) / 2;
            medians[i] = arr[medianIndex];
        }
        
        // Recursively find median of medians
        if (medians.length == 1) {
            return medians[0];
        } else {
            return select(medians, 0, medians.length - 1, medians.length / 2, metrics);
        }
    }
    
    /**
     * Partition the array around a pivot value.
     * @param arr the array to partition
     * @param lo starting index
     * @param hi ending index
     * @param pivotValue the pivot value
     * @param metrics metrics tracker
     * @return the final position of the pivot
     */
    private static int partition(int[] arr, int lo, int hi, int pivotValue, Metrics metrics) {
        // Find pivot index
        int pivotIndex = -1;
        for (int i = lo; i <= hi; i++) {
            metrics.addComparison();
            if (arr[i] == pivotValue) {
                pivotIndex = i;
                break;
            }
        }
        
        // Move pivot to end
        if (pivotIndex != hi) {
            ArrayUtils.swap(arr, pivotIndex, hi);
            metrics.addSwap();
        }
        
        // Partition around pivot
        int i = lo - 1;
        for (int j = lo; j < hi; j++) {
            metrics.addComparison();
            if (arr[j] <= pivotValue) {
                i++;
                if (i != j) {
                    ArrayUtils.swap(arr, i, j);
                    metrics.addSwap();
                }
            }
        }
        
        // Move pivot to final position
        ArrayUtils.swap(arr, i + 1, hi);
        metrics.addSwap();
        
        return i + 1;
    }
    
    /**
     * Find the k-th smallest element and return a copy (non-destructive).
     * @param arr the array to search
     * @param k the index of the element to find
     * @param metrics metrics tracker
     * @return the k-th smallest element
     */
    public static int selectCopy(int[] arr, int k, Metrics metrics) {
        if (arr == null) {
            throw new IllegalArgumentException("Array cannot be null");
        }
        
        int[] copy = new int[arr.length];
        System.arraycopy(arr, 0, copy, 0, arr.length);
        metrics.addCopies(arr.length);
        metrics.addAllocation();
        
        return select(copy, k, metrics);
    }
}

