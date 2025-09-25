package algorithms;

import utils.ArrayUtils;
import utils.Metrics;

/**
 * Optimized MergeSort implementation with:
 * - Reusable buffer to avoid repeated allocations
 * - Cutoff to insertion sort for small arrays
 * - Skip merge if already sorted
 * - Proper metrics tracking
 */
public class MergeSort {
    
    private static final int CUTOFF = 16;
    
    /**
     * Sort an array using merge sort algorithm.
     * @param arr the array to sort
     * @param metrics metrics tracker
     */
    public static void sort(int[] arr, Metrics metrics) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        
        // Create reusable buffer once
        int[] aux = new int[arr.length];
        metrics.addAllocation();
        
        sort(arr, aux, 0, arr.length - 1, metrics);
    }
    
    /**
     * Recursive merge sort implementation.
     * @param arr the array to sort
     * @param aux auxiliary array for merging
     * @param lo starting index (inclusive)
     * @param hi ending index (inclusive)
     * @param metrics metrics tracker
     */
    private static void sort(int[] arr, int[] aux, int lo, int hi, Metrics metrics) {
        metrics.enterRecursion();
        
        // Use insertion sort for small arrays
        if (hi - lo + 1 <= CUTOFF) {
            ArrayUtils.insertionSort(arr, lo, hi + 1, metrics);
            metrics.exitRecursion();
            return;
        }
        
        int mid = lo + (hi - lo) / 2;
        
        // Sort left half
        sort(arr, aux, lo, mid, metrics);
        
        // Sort right half
        sort(arr, aux, mid + 1, hi, metrics);
        
        // Skip merge if already sorted
        metrics.addComparison();
        if (arr[mid] <= arr[mid + 1]) {
            metrics.exitRecursion();
            return;
        }
        
        // Merge the two halves
        merge(arr, aux, lo, mid, hi, metrics);
        
        metrics.exitRecursion();
    }
    
    /**
     * Merge two sorted halves of the array.
     * @param arr the array to merge
     * @param aux auxiliary array
     * @param lo starting index
     * @param mid middle index
     * @param hi ending index
     * @param metrics metrics tracker
     */
    private static void merge(int[] arr, int[] aux, int lo, int mid, int hi, Metrics metrics) {
        // Copy to auxiliary array
        ArrayUtils.copyRange(arr, lo, aux, lo, hi - lo + 1, metrics);
        
        int i = lo, j = mid + 1;
        
        for (int k = lo; k <= hi; k++) {
            if (i > mid) {
                // Left half exhausted
                arr[k] = aux[j++];
                metrics.addCopy();
            } else if (j > hi) {
                // Right half exhausted
                arr[k] = aux[i++];
                metrics.addCopy();
            } else {
                // Compare and copy smaller element
                metrics.addComparison();
                if (aux[j] < aux[i]) {
                    arr[k] = aux[j++];
                } else {
                    arr[k] = aux[i++];
                }
                metrics.addCopy();
            }
        }
    }
    
    /**
     * Sort an array and return a copy (non-destructive).
     * @param arr the array to sort
     * @param metrics metrics tracker
     * @return sorted copy of the array
     */
    public static int[] sortCopy(int[] arr, Metrics metrics) {
        if (arr == null) {
            return null;
        }
        
        int[] copy = new int[arr.length];
        System.arraycopy(arr, 0, copy, 0, arr.length);
        metrics.addCopies(arr.length);
        metrics.addAllocation();
        
        sort(copy, metrics);
        return copy;
    }
}

