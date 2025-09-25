package algorithms;

import utils.ArrayUtils;
import utils.Metrics;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Closest Pair of Points algorithm using divide and conquer.
 * Finds the closest pair of points in O(n log n) time.
 */
public class ClosestPair {
    
    /**
     * Find the closest pair of points and return the minimum distance.
     * @param points array of 2D points
     * @param metrics metrics tracker
     * @return minimum distance between any two points
     * @throws IllegalArgumentException if points array is null or has less than 2 points
     */
    public static double closestPair(ArrayUtils.Point[] points, Metrics metrics) {
        if (points == null || points.length < 2) {
            throw new IllegalArgumentException("At least 2 points are required");
        }
        
        // Create copies to avoid modifying original arrays
        ArrayUtils.Point[] pointsByX = new ArrayUtils.Point[points.length];
        ArrayUtils.Point[] pointsByY = new ArrayUtils.Point[points.length];
        
        System.arraycopy(points, 0, pointsByX, 0, points.length);
        System.arraycopy(points, 0, pointsByY, 0, points.length);
        
        metrics.addCopies(points.length * 2);
        metrics.addAllocations(2);
        
        // Sort by x-coordinate
        Arrays.sort(pointsByX, Comparator.comparingDouble(p -> p.x));
        metrics.addComparisons(points.length * (int) Math.log(points.length));
        
        // Sort by y-coordinate
        Arrays.sort(pointsByY, Comparator.comparingDouble(p -> p.y));
        metrics.addComparisons(points.length * (int) Math.log(points.length));
        
        return closestPairRecursive(pointsByX, pointsByY, 0, points.length - 1, metrics);
    }
    
    /**
     * Recursive closest pair algorithm.
     * @param pointsByX points sorted by x-coordinate
     * @param pointsByY points sorted by y-coordinate
     * @param left left boundary index
     * @param right right boundary index
     * @param metrics metrics tracker
     * @return minimum distance in this range
     */
    private static double closestPairRecursive(ArrayUtils.Point[] pointsByX, ArrayUtils.Point[] pointsByY, 
                                             int left, int right, Metrics metrics) {
        metrics.enterRecursion();
        
        int n = right - left + 1;
        
        // Base case: brute force for small arrays
        if (n <= 3) {
            double minDist = bruteForceClosestPair(pointsByX, left, right, metrics);
            metrics.exitRecursion();
            return minDist;
        }
        
        int mid = left + (right - left) / 2;
        ArrayUtils.Point midPoint = pointsByX[mid];
        
        // Divide: split points by x-coordinate
        ArrayUtils.Point[] leftPointsByY = new ArrayUtils.Point[mid - left + 1];
        ArrayUtils.Point[] rightPointsByY = new ArrayUtils.Point[right - mid];
        
        int leftIdx = 0, rightIdx = 0;
        for (ArrayUtils.Point point : pointsByY) {
            metrics.addComparison();
            if (point.x <= midPoint.x) {
                leftPointsByY[leftIdx++] = point;
            } else {
                rightPointsByY[rightIdx++] = point;
            }
        }
        
        metrics.addCopies(n);
        metrics.addAllocations(2);
        
        // Conquer: find closest pairs in left and right halves
        double leftMin = closestPairRecursive(pointsByX, leftPointsByY, left, mid, metrics);
        double rightMin = closestPairRecursive(pointsByX, rightPointsByY, mid + 1, right, metrics);
        
        double minDist = Math.min(leftMin, rightMin);
        
        // Combine: check points in the strip
        double stripMin = closestInStrip(pointsByY, midPoint, minDist, metrics);
        
        double result = Math.min(minDist, stripMin);
        metrics.exitRecursion();
        return result;
    }
    
    /**
     * Brute force closest pair for small arrays.
     * @param points array of points
     * @param left left boundary
     * @param right right boundary
     * @param metrics metrics tracker
     * @return minimum distance
     */
    private static double bruteForceClosestPair(ArrayUtils.Point[] points, int left, int right, Metrics metrics) {
        double minDist = Double.POSITIVE_INFINITY;
        
        for (int i = left; i <= right; i++) {
            for (int j = i + 1; j <= right; j++) {
                metrics.addComparison();
                double dist = points[i].distance(points[j]);
                if (dist < minDist) {
                    minDist = dist;
                }
            }
        }
        
        return minDist;
    }
    
    /**
     * Find closest points in the strip around the dividing line.
     * @param pointsByY points sorted by y-coordinate
     * @param midPoint the middle point
     * @param minDist current minimum distance
     * @param metrics metrics tracker
     * @return minimum distance in the strip
     */
    private static double closestInStrip(ArrayUtils.Point[] pointsByY, ArrayUtils.Point midPoint, 
                                       double minDist, Metrics metrics) {
        double minStripDist = minDist;
        
        // Create strip of points within minDist of the dividing line
        java.util.List<ArrayUtils.Point> strip = new java.util.ArrayList<>();
        for (ArrayUtils.Point point : pointsByY) {
            metrics.addComparison();
            if (Math.abs(point.x - midPoint.x) < minDist) {
                strip.add(point);
            }
        }
        
        // Check only up to 7 neighbors for each point in the strip
        for (int i = 0; i < strip.size(); i++) {
            for (int j = i + 1; j < Math.min(i + 8, strip.size()); j++) {
                metrics.addComparison();
                double dist = strip.get(i).distance(strip.get(j));
                if (dist < minStripDist) {
                    minStripDist = dist;
                }
            }
        }
        
        return minStripDist;
    }
    
    /**
     * Brute force implementation for comparison and testing.
     * @param points array of points
     * @param metrics metrics tracker
     * @return minimum distance
     */
    public static double bruteForceClosestPair(ArrayUtils.Point[] points, Metrics metrics) {
        if (points == null || points.length < 2) {
            throw new IllegalArgumentException("At least 2 points are required");
        }
        
        double minDist = Double.POSITIVE_INFINITY;
        
        for (int i = 0; i < points.length; i++) {
            for (int j = i + 1; j < points.length; j++) {
                metrics.addComparison();
                double dist = points[i].distance(points[j]);
                if (dist < minDist) {
                    minDist = dist;
                }
            }
        }
        
        return minDist;
    }
    
    /**
     * Find closest pair and return a copy (non-destructive).
     * @param points array of points
     * @param metrics metrics tracker
     * @return minimum distance
     */
    public static double closestPairCopy(ArrayUtils.Point[] points, Metrics metrics) {
        if (points == null) {
            throw new IllegalArgumentException("Points array cannot be null");
        }
        
        ArrayUtils.Point[] copy = new ArrayUtils.Point[points.length];
        for (int i = 0; i < points.length; i++) {
            copy[i] = new ArrayUtils.Point(points[i].x, points[i].y);
        }
        
        metrics.addCopies(points.length);
        metrics.addAllocations(points.length);
        
        return closestPair(copy, metrics);
    }
}

