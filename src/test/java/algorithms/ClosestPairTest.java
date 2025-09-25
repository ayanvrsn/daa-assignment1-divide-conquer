package algorithms;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import utils.ArrayUtils;
import utils.Metrics;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ClosestPair algorithm.
 */
public class ClosestPairTest {
    
    private Metrics metrics;
    private Random random;
    
    @BeforeEach
    void setUp() {
        metrics = new Metrics();
        random = new Random(42); // Fixed seed for deterministic tests
    }
    
    @Test
    void testTwoPoints() {
        ArrayUtils.Point[] points = {
            new ArrayUtils.Point(0, 0),
            new ArrayUtils.Point(3, 4)
        };
        
        double result = ClosestPair.closestPair(points, metrics);
        assertEquals(5.0, result, 1e-9);
    }
    
    @Test
    void testThreePoints() {
        ArrayUtils.Point[] points = {
            new ArrayUtils.Point(0, 0),
            new ArrayUtils.Point(1, 1),
            new ArrayUtils.Point(2, 0)
        };
        
        double result = ClosestPair.closestPair(points, metrics);
        assertEquals(Math.sqrt(2), result, 1e-9);
    }
    
    @Test
    void testSquare() {
        ArrayUtils.Point[] points = {
            new ArrayUtils.Point(0, 0),
            new ArrayUtils.Point(1, 0),
            new ArrayUtils.Point(0, 1),
            new ArrayUtils.Point(1, 1)
        };
        
        double result = ClosestPair.closestPair(points, metrics);
        assertEquals(1.0, result, 1e-9);
    }
    
    @Test
    void testCollinearPoints() {
        ArrayUtils.Point[] points = {
            new ArrayUtils.Point(0, 0),
            new ArrayUtils.Point(1, 0),
            new ArrayUtils.Point(2, 0),
            new ArrayUtils.Point(3, 0)
        };
        
        double result = ClosestPair.closestPair(points, metrics);
        assertEquals(1.0, result, 1e-9);
    }
    
    @Test
    void testDuplicatePoints() {
        ArrayUtils.Point[] points = {
            new ArrayUtils.Point(0, 0),
            new ArrayUtils.Point(0, 0),
            new ArrayUtils.Point(1, 1)
        };
        
        double result = ClosestPair.closestPair(points, metrics);
        assertEquals(0.0, result, 1e-9);
    }
    
    @Test
    void testRandomPoints() {
        int n = 100;
        ArrayUtils.Point[] points = ArrayUtils.generateRandomPoints(n, random);
        
        double result = ClosestPair.closestPair(points, metrics);
        double bruteForce = ClosestPair.bruteForceClosestPair(points, new Metrics());
        
        assertEquals(bruteForce, result, 1e-9);
    }
    
    @Test
    void testLargeRandomPoints() {
        int n = 1000;
        ArrayUtils.Point[] points = ArrayUtils.generateRandomPoints(n, random);
        
        double result = ClosestPair.closestPair(points, metrics);
        double bruteForce = ClosestPair.bruteForceClosestPair(points, new Metrics());
        
        assertEquals(bruteForce, result, 1e-9);
    }
    
    @Test
    void testNullPoints() {
        assertThrows(IllegalArgumentException.class, () -> 
            ClosestPair.closestPair(null, metrics));
    }
    
    @Test
    void testEmptyPoints() {
        ArrayUtils.Point[] points = {};
        assertThrows(IllegalArgumentException.class, () -> 
            ClosestPair.closestPair(points, metrics));
    }
    
    @Test
    void testSinglePoint() {
        ArrayUtils.Point[] points = {new ArrayUtils.Point(0, 0)};
        assertThrows(IllegalArgumentException.class, () -> 
            ClosestPair.closestPair(points, metrics));
    }
    
    @Test
    void testClosestPairCopy() {
        ArrayUtils.Point[] original = {
            new ArrayUtils.Point(0, 0),
            new ArrayUtils.Point(3, 4),
            new ArrayUtils.Point(1, 1)
        };
        
        double result = ClosestPair.closestPairCopy(original, metrics);
        double expected = ClosestPair.closestPair(original, new Metrics());
        
        assertEquals(expected, result, 1e-9);
    }
    
    @Test
    void testMetricsTracking() {
        ArrayUtils.Point[] points = ArrayUtils.generateRandomPoints(100, random);
        metrics.reset();
        
        ClosestPair.closestPair(points, metrics);
        
        assertTrue(metrics.comparisons > 0, "Should track comparisons");
        assertTrue(metrics.copies > 0, "Should track copies");
        assertTrue(metrics.maxDepth > 0, "Should track max depth");
        assertTrue(metrics.allocations > 0, "Should track allocations");
    }
    
    @Test
    void testBruteForceComparison() {
        // Test that divide-and-conquer matches brute force for small arrays
        for (int n = 2; n <= 20; n++) {
            ArrayUtils.Point[] points = ArrayUtils.generateRandomPoints(n, random);
            
            double divideConquer = ClosestPair.closestPair(points, new Metrics());
            double bruteForce = ClosestPair.bruteForceClosestPair(points, new Metrics());
            
            assertEquals(bruteForce, divideConquer, 1e-9, "Failed for n=" + n);
        }
    }
    
    @Test
    void testKnownPoints() {
        // Test with known points where we can calculate the answer manually
        ArrayUtils.Point[] points = {
            new ArrayUtils.Point(0, 0),
            new ArrayUtils.Point(1, 0),
            new ArrayUtils.Point(0, 1),
            new ArrayUtils.Point(1, 1),
            new ArrayUtils.Point(0.5, 0.5)
        };
        
        double result = ClosestPair.closestPair(points, metrics);
        // The closest pair should be (0,0) to (0.5,0.5) with distance sqrt(0.5)
        double expected = Math.sqrt(0.5);
        assertEquals(expected, result, 1e-9);
    }
    
    @Test
    void testVerticalStrip() {
        // Test points that form a vertical strip
        ArrayUtils.Point[] points = {
            new ArrayUtils.Point(0, 0),
            new ArrayUtils.Point(0, 1),
            new ArrayUtils.Point(0, 2),
            new ArrayUtils.Point(0, 3)
        };
        
        double result = ClosestPair.closestPair(points, metrics);
        assertEquals(1.0, result, 1e-9);
    }
    
    @Test
    void testHorizontalStrip() {
        // Test points that form a horizontal strip
        ArrayUtils.Point[] points = {
            new ArrayUtils.Point(0, 0),
            new ArrayUtils.Point(1, 0),
            new ArrayUtils.Point(2, 0),
            new ArrayUtils.Point(3, 0)
        };
        
        double result = ClosestPair.closestPair(points, metrics);
        assertEquals(1.0, result, 1e-9);
    }
}

