package utils;

import java.util.Arrays;
import java.util.Random;

/**
 * Utility class for array operations and data generation.
 */
public class ArrayUtils {
    
    /**
     * Swap two elements in an array.
     * @param arr the array
     * @param i first index
     * @param j second index
     */
    public static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
    
    /**
     * Shuffle an array using Fisher-Yates algorithm.
     * @param arr the array to shuffle
     * @param rnd random number generator
     */
    public static void shuffle(int[] arr, Random rnd) {
        for (int i = arr.length - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            swap(arr, i, j);
        }
    }
    
    /**
     * Insertion sort for small arrays (used as cutoff in merge sort).
     * @param arr the array to sort
     * @param lo starting index (inclusive)
     * @param hi ending index (exclusive)
     * @param metrics metrics tracker
     */
    public static void insertionSort(int[] arr, int lo, int hi, Metrics metrics) {
        for (int i = lo + 1; i < hi; i++) {
            int key = arr[i];
            int j = i - 1;
            
            while (j >= lo) {
                metrics.addComparison();
                if (arr[j] <= key) {
                    break;
                }
                arr[j + 1] = arr[j];
                metrics.addCopy();
                j--;
            }
            arr[j + 1] = key;
        }
    }
    
    /**
     * Copy a range of elements from source to destination.
     * @param src source array
     * @param srcPos starting position in source
     * @param dest destination array
     * @param destPos starting position in destination
     * @param length number of elements to copy
     * @param metrics metrics tracker
     */
    public static void copyRange(int[] src, int srcPos, int[] dest, int destPos, int length, Metrics metrics) {
        System.arraycopy(src, srcPos, dest, destPos, length);
        metrics.addCopies(length);
    }
    
    /**
     * Generate a random integer array.
     * @param n array size
     * @param min minimum value (inclusive)
     * @param max maximum value (exclusive)
     * @param rnd random number generator
     * @return random integer array
     */
    public static int[] generateRandomIntArray(int n, int min, int max, Random rnd) {
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) {
            arr[i] = rnd.nextInt(max - min) + min;
        }
        return arr;
    }
    
    /**
     * Generate a random array of 2D points.
     * @param n number of points
     * @param rnd random number generator
     * @return array of random points
     */
    public static Point[] generateRandomPoints(int n, Random rnd) {
        Point[] points = new Point[n];
        for (int i = 0; i < n; i++) {
            points[i] = new Point(rnd.nextDouble() * 1000, rnd.nextDouble() * 1000);
        }
        return points;
    }
    
    /**
     * Generate a sorted array.
     * @param n array size
     * @return sorted array
     */
    public static int[] generateSortedArray(int n) {
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) {
            arr[i] = i;
        }
        return arr;
    }
    
    /**
     * Generate a reverse sorted array.
     * @param n array size
     * @return reverse sorted array
     */
    public static int[] generateReverseArray(int n) {
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) {
            arr[i] = n - 1 - i;
        }
        return arr;
    }
    
    /**
     * Generate an array with all equal elements.
     * @param n array size
     * @param value the value to fill
     * @return array with all equal elements
     */
    public static int[] generateEqualArray(int n, int value) {
        int[] arr = new int[n];
        Arrays.fill(arr, value);
        return arr;
    }
    
    /**
     * Check if an array is sorted in ascending order.
     * @param arr the array to check
     * @return true if sorted, false otherwise
     */
    public static boolean isSorted(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] < arr[i - 1]) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Simple 2D point class for closest pair algorithm.
     */
    public static class Point {
        public final double x;
        public final double y;
        
        public Point(double x, double y) {
            this.x = x;
            this.y = y;
        }
        
        /**
         * Calculate squared distance to another point.
         * @param other the other point
         * @return squared distance
         */
        public double distanceSquared(Point other) {
            double dx = this.x - other.x;
            double dy = this.y - other.y;
            return dx * dx + dy * dy;
        }
        
        /**
         * Calculate distance to another point.
         * @param other the other point
         * @return distance
         */
        public double distance(Point other) {
            return Math.sqrt(distanceSquared(other));
        }
        
        @Override
        public String toString() {
            return String.format("(%.2f, %.2f)", x, y);
        }
        
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Point point = (Point) obj;
            return Double.compare(point.x, x) == 0 && Double.compare(point.y, y) == 0;
        }
        
        @Override
        public int hashCode() {
            return Double.hashCode(x) * 31 + Double.hashCode(y);
        }
    }
}
