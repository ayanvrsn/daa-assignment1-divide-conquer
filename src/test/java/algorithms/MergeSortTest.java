package algorithms;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import utils.ArrayUtils;
import utils.Metrics;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for MergeSort algorithm.
 */
public class MergeSortTest {
    
    private Metrics metrics;
    private Random random;
    
    @BeforeEach
    void setUp() {
        metrics = new Metrics();
        random = new Random(42); // Fixed seed for deterministic tests
    }
    
    @Test
    void testEmptyArray() {
        int[] arr = {};
        MergeSort.sort(arr, metrics);
        assertArrayEquals(new int[]{}, arr);
    }
    
    @Test
    void testSingleElement() {
        int[] arr = {42};
        MergeSort.sort(arr, metrics);
        assertArrayEquals(new int[]{42}, arr);
    }
    
    @Test
    void testTwoElements() {
        int[] arr = {2, 1};
        MergeSort.sort(arr, metrics);
        assertArrayEquals(new int[]{1, 2}, arr);
    }
    
    @Test
    void testRandomArray() {
        int[] arr = {64, 34, 25, 12, 22, 11, 90};
        int[] expected = arr.clone();
        Arrays.sort(expected);
        
        MergeSort.sort(arr, metrics);
        assertArrayEquals(expected, arr);
    }
    
    @Test
    void testSortedArray() {
        int[] arr = {1, 2, 3, 4, 5};
        int[] original = arr.clone();
        
        MergeSort.sort(arr, metrics);
        assertArrayEquals(original, arr);
    }
    
    @Test
    void testReverseArray() {
        int[] arr = {5, 4, 3, 2, 1};
        int[] expected = {1, 2, 3, 4, 5};
        
        MergeSort.sort(arr, metrics);
        assertArrayEquals(expected, arr);
    }
    
    @Test
    void testAllEqual() {
        int[] arr = {7, 7, 7, 7, 7};
        int[] original = arr.clone();
        
        MergeSort.sort(arr, metrics);
        assertArrayEquals(original, arr);
    }
    
    @Test
    void testDuplicates() {
        int[] arr = {3, 1, 4, 1, 5, 9, 2, 6, 5, 3};
        int[] expected = arr.clone();
        Arrays.sort(expected);
        
        MergeSort.sort(arr, metrics);
        assertArrayEquals(expected, arr);
    }
    
    @Test
    void testLargeArray() {
        int n = 1000;
        int[] arr = ArrayUtils.generateRandomIntArray(n, 0, n, random);
        int[] expected = arr.clone();
        Arrays.sort(expected);
        
        MergeSort.sort(arr, metrics);
        assertArrayEquals(expected, arr);
    }
    
    @Test
    void testNullArray() {
        assertDoesNotThrow(() -> MergeSort.sort(null, metrics));
    }
    
    @Test
    void testSortCopy() {
        int[] original = {64, 34, 25, 12, 22, 11, 90};
        int[] expected = original.clone();
        Arrays.sort(expected);
        
        int[] result = MergeSort.sortCopy(original, metrics);
        
        // Original should be unchanged
        assertArrayEquals(new int[]{64, 34, 25, 12, 22, 11, 90}, original);
        // Result should be sorted
        assertArrayEquals(expected, result);
    }
    
    @Test
    void testMetricsTracking() {
        int[] arr = {3, 1, 4, 1, 5};
        metrics.reset();
        
        MergeSort.sort(arr, metrics);
        
        assertTrue(metrics.comparisons > 0, "Should track comparisons");
        assertTrue(metrics.copies > 0, "Should track copies");
        assertTrue(metrics.maxDepth > 0, "Should track max depth");
        assertTrue(metrics.allocations > 0, "Should track allocations");
    }
    
    @Test
    void testCutoffBehavior() {
        // Test with array smaller than CUTOFF (16)
        int[] arr = {5, 2, 8, 1, 9};
        metrics.reset();
        
        MergeSort.sort(arr, metrics);
        
        // Should still work correctly
        assertTrue(ArrayUtils.isSorted(arr));
    }
}
