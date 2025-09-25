package algorithms;

import utils.ArrayUtils;
import utils.Metrics;

import java.util.Random;

/**
 * Optimized QuickSort implementation with:
 * - Randomized pivot selection
 * - Tail recursion elimination (iterative processing of larger partition)
 * - 3-way partitioning for handling duplicates
 * - Proper metrics tracking
 */
public class QuickSort {
    
    private static final Random RANDOM = new Random();
    
    /**
     * Sort an array using quick sort algorithm.
     * @param arr the array to sort
     * @param metrics metrics tracker
     */
    public static void sort(int[] arr, Metrics metrics) {
        if (arr == null || arr.length <= 1) {
            return;
        }
        
        // Shuffle for randomized pivot selection
        ArrayUtils.shuffle(arr, RANDOM);
        
        sort(arr, 0, arr.length - 1, metrics);
    }
    
    /**
     * Recursive quick sort with tail recursion elimination.
     * @param arr the array to sort
     * @param lo starting index (inclusive)
     * @param hi ending index (inclusive)
     * @param metrics metrics tracker
     */
    private static void sort(int[] arr, int lo, int hi, Metrics metrics) {
        // Use iterative approach with tail recursion elimination
        while (lo < hi) {
            metrics.enterRecursion();
            
            // Partition the array
            int[] pivotIndices = partition3Way(arr, lo, hi, metrics);
            int lt = pivotIndices[0];
            int gt = pivotIndices[1];
            
            metrics.exitRecursion();
            
            // Tail recursion elimination: recurse into smaller partition
            if (lt - lo < hi - gt) {
                // Left partition is smaller
                sort(arr, lo, lt - 1, metrics);
                lo = gt + 1; // Process right partition iteratively
            } else {
                // Right partition is smaller
                sort(arr, gt + 1, hi, metrics);
                hi = lt - 1; // Process left partition iteratively
            }
        }
    }
    
    /**
     * 3-way partitioning (Dutch National Flag algorithm).
     * Partitions array into three parts: < pivot, = pivot, > pivot.
     * @param arr the array to partition
     * @param lo starting index
     * @param hi ending index
     * @param metrics metrics tracker
     * @return array with [lt, gt] where lt is start of equal elements, gt is end of equal elements
     */
    private static int[] partition3Way(int[] arr, int lo, int hi, Metrics metrics) {
        int pivot = arr[lo];
        int lt = lo;      // arr[lo..lt-1] < pivot
        int i = lo + 1;   // arr[lt..i-1] = pivot
        int gt = hi;      // arr[gt+1..hi] > pivot
        
        while (i <= gt) {
            metrics.addComparison();
            if (arr[i] < pivot) {
                ArrayUtils.swap(arr, lt++, i++);
                metrics.addSwap();
            } else if (arr[i] > pivot) {
                ArrayUtils.swap(arr, i, gt--);
                metrics.addSwap();
            } else {
                i++;
            }
        }
        
        return new int[]{lt, gt};
    }
    
    /**
     * Standard 2-way partitioning (Lomuto partition scheme).
     * @param arr the array to partition
     * @param lo starting index
     * @param hi ending index
     * @param metrics metrics tracker
     * @return final position of pivot
     */
    private static int partition(int[] arr, int lo, int hi, Metrics metrics) {
        int pivot = arr[hi];
        int i = lo - 1;
        
        for (int j = lo; j < hi; j++) {
            metrics.addComparison();
            if (arr[j] <= pivot) {
                i++;
                ArrayUtils.swap(arr, i, j);
                metrics.addSwap();
            }
        }
        
        ArrayUtils.swap(arr, i + 1, hi);
        metrics.addSwap();
        return i + 1;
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

