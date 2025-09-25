package algorithms;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import utils.ArrayUtils;
import utils.Metrics;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DeterministicSelect algorithm.
 */
public class DeterministicSelectTest {
    
    private Metrics metrics;
    private Random random;
    
    @BeforeEach
    void setUp() {
        metrics = new Metrics();
        random = new Random(42); // Fixed seed for deterministic tests
    }
    
    @Test
    void testSingleElement() {
        int[] arr = {42};
        int result = DeterministicSelect.select(arr, 0, metrics);
        assertEquals(42, result);
    }
    
    @Test
    void testTwoElements() {
        int[] arr = {2, 1};
        int result0 = DeterministicSelect.select(arr, 0, metrics);
        int result1 = DeterministicSelect.select(arr, 1, metrics);
        assertEquals(1, result0);
        assertEquals(2, result1);
    }
    
    @Test
    void testRandomArray() {
        int[] arr = {64, 34, 25, 12, 22, 11, 90};
        int[] sorted = arr.clone();
        Arrays.sort(sorted);
        
        for (int k = 0; k < arr.length; k++) {
            int result = DeterministicSelect.select(arr, k, metrics);
            assertEquals(sorted[k], result, "k=" + k);
        }
    }
    
    @Test
    void testSortedArray() {
        int[] arr = {1, 2, 3, 4, 5};
        
        for (int k = 0; k < arr.length; k++) {
            int result = DeterministicSelect.select(arr, k, metrics);
            assertEquals(k + 1, result, "k=" + k);
        }
    }
    
    @Test
    void testReverseArray() {
        int[] arr = {5, 4, 3, 2, 1};
        int[] sorted = {1, 2, 3, 4, 5};
        
        for (int k = 0; k < arr.length; k++) {
            int result = DeterministicSelect.select(arr, k, metrics);
            assertEquals(sorted[k], result, "k=" + k);
        }
    }
    
    @Test
    void testAllEqual() {
        int[] arr = {7, 7, 7, 7, 7};
        
        for (int k = 0; k < arr.length; k++) {
            int result = DeterministicSelect.select(arr, k, metrics);
            assertEquals(7, result, "k=" + k);
        }
    }
    
    @Test
    void testDuplicates() {
        int[] arr = {3, 1, 4, 1, 5, 9, 2, 6, 5, 3};
        int[] sorted = arr.clone();
        Arrays.sort(sorted);
        
        for (int k = 0; k < arr.length; k++) {
            int result = DeterministicSelect.select(arr, k, metrics);
            assertEquals(sorted[k], result, "k=" + k);
        }
    }
    
    @Test
    void testLargeArray() {
        int n = 1000;
        int[] arr = ArrayUtils.generateRandomIntArray(n, 0, n, random);
        int[] sorted = arr.clone();
        Arrays.sort(sorted);
        
        // Test several k values
        int[] kValues = {0, n/4, n/2, 3*n/4, n-1};
        for (int k : kValues) {
            int result = DeterministicSelect.select(arr, k, metrics);
            assertEquals(sorted[k], result, "k=" + k);
        }
    }
    
    @Test
    void testNullArray() {
        assertThrows(IllegalArgumentException.class, () -> 
            DeterministicSelect.select(null, 0, metrics));
    }
    
    @Test
    void testEmptyArray() {
        int[] arr = {};
        assertThrows(IllegalArgumentException.class, () -> 
            DeterministicSelect.select(arr, 0, metrics));
    }
    
    @Test
    void testInvalidK() {
        int[] arr = {1, 2, 3, 4, 5};
        
        assertThrows(IllegalArgumentException.class, () -> 
            DeterministicSelect.select(arr, -1, metrics));
        assertThrows(IllegalArgumentException.class, () -> 
            DeterministicSelect.select(arr, 5, metrics));
    }
    
    @Test
    void testSelectCopy() {
        int[] original = {64, 34, 25, 12, 22, 11, 90};
        int[] sorted = original.clone();
        Arrays.sort(sorted);
        
        int result = DeterministicSelect.selectCopy(original, 3, metrics);
        
        // Original should be unchanged
        assertArrayEquals(new int[]{64, 34, 25, 12, 22, 11, 90}, original);
        // Result should be correct
        assertEquals(sorted[3], result);
    }
    
    @Test
    void testMetricsTracking() {
        int[] arr = {3, 1, 4, 1, 5};
        metrics.reset();
        
        DeterministicSelect.select(arr, 2, metrics);
        
        assertTrue(metrics.comparisons > 0, "Should track comparisons");
        assertTrue(metrics.copies > 0, "Should track copies");
        assertTrue(metrics.maxDepth > 0, "Should track max depth");
        assertTrue(metrics.allocations > 0, "Should track allocations");
    }
    
    @Test
    void testMedianSelection() {
        int[] arr = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        int median = DeterministicSelect.select(arr, arr.length / 2, metrics);
        assertEquals(6, median); // 0-based indexing, so median is at index 5
    }
    
    @Test
    void testMultipleSeeds() {
        // Test with different random seeds to ensure deterministic behavior
        for (int seed = 0; seed < 10; seed++) {
            Random testRandom = new Random(seed);
            int[] arr = ArrayUtils.generateRandomIntArray(100, 0, 1000, testRandom);
            int[] sorted = arr.clone();
            Arrays.sort(sorted);
            
            for (int k = 0; k < arr.length; k += 10) { // Test every 10th element
                int result = DeterministicSelect.select(arr, k, metrics);
                assertEquals(sorted[k], result, "Seed=" + seed + ", k=" + k);
            }
        }
    }
}

