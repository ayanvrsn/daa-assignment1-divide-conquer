package algorithms;

import utils.ArrayUtils;
import utils.CSVWriter;
import utils.Metrics;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;

/**
 * Command-line interface for running algorithm experiments.
 * Supports MergeSort, QuickSort, Determi
 * nisticSelect, and ClosestPair algorithms.
 */
public class Main {
    
    private static final String USAGE = 
        "Usage: java algorithms.Main --algo <algorithm> --n <size> --runs <runs> --out <output> [options]\n" +
        "Algorithms: mergesort, quicksort, select, closest\n" +
        "Options:\n" +
        "  --seed <seed>     Random seed (default: current time)\n" +
        "  --k <index>       Index for select algorithm (default: n/2)\n" +
        "  --jmh             Enable JMH benchmarking (future feature)\n" +
        "\n" +
        "Examples:\n" +
        "  java algorithms.Main --algo mergesort --n 100000 --runs 5 --out results/out.csv\n" +
        "  java algorithms.Main --algo select --n 10000 --runs 3 --k 5000 --out results/select.csv\n" +
        "  java algorithms.Main --algo closest --n 2000 --runs 5 --out results/closest.csv";
    
    public static void main(String[] args) {
        try {
            Arguments arguments = parseArguments(args);
            if (arguments == null) {
                System.err.println(USAGE);
                System.exit(1);
            }
            
            // Create output directory
            Path outputPath = Paths.get(arguments.outputFile);
            CSVWriter.createResultsDirectory(outputPath);
            
            // Write CSV header
            CSVWriter.writeHeader(outputPath);
            
            // Run experiments
            runExperiments(arguments);
            
            System.out.println("Experiments completed successfully. Results saved to: " + arguments.outputFile);
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    /**
     * Parse command line arguments.
     * @param args command line arguments
     * @return parsed arguments or null if invalid
     */
    private static Arguments parseArguments(String[] args) {
        Arguments arguments = new Arguments();
        
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--algo":
                    if (i + 1 < args.length) {
                        arguments.algorithm = args[++i];
                    } else {
                        System.err.println("Error: --algo requires a value");
                        return null;
                    }
                    break;
                case "--n":
                    if (i + 1 < args.length) {
                        try {
                            arguments.n = Integer.parseInt(args[++i]);
                        } catch (NumberFormatException e) {
                            System.err.println("Error: --n must be a valid integer");
                            return null;
                        }
                    } else {
                        System.err.println("Error: --n requires a value");
                        return null;
                    }
                    break;
                case "--runs":
                    if (i + 1 < args.length) {
                        try {
                            arguments.runs = Integer.parseInt(args[++i]);
                        } catch (NumberFormatException e) {
                            System.err.println("Error: --runs must be a valid integer");
                            return null;
                        }
                    } else {
                        System.err.println("Error: --runs requires a value");
                        return null;
                    }
                    break;
                case "--out":
                    if (i + 1 < args.length) {
                        arguments.outputFile = args[++i];
                    } else {
                        System.err.println("Error: --out requires a value");
                        return null;
                    }
                    break;
                case "--seed":
                    if (i + 1 < args.length) {
                        try {
                            arguments.seed = Long.parseLong(args[++i]);
                        } catch (NumberFormatException e) {
                            System.err.println("Error: --seed must be a valid long");
                            return null;
                        }
                    } else {
                        System.err.println("Error: --seed requires a value");
                        return null;
                    }
                    break;
                case "--k":
                    if (i + 1 < args.length) {
                        try {
                            arguments.k = Integer.parseInt(args[++i]);
                        } catch (NumberFormatException e) {
                            System.err.println("Error: --k must be a valid integer");
                            return null;
                        }
                    } else {
                        System.err.println("Error: --k requires a value");
                        return null;
                    }
                    break;
                case "--jmh":
                    arguments.jmh = true;
                    break;
                default:
                    System.err.println("Error: Unknown argument: " + args[i]);
                    return null;
            }
        }
        
        // Validate required arguments
        if (arguments.algorithm == null || arguments.n <= 0 || arguments.runs <= 0 || arguments.outputFile == null) {
            System.err.println("Error: Missing required arguments");
            return null;
        }
        
        // Set default values
        if (arguments.seed == 0) {
            arguments.seed = System.currentTimeMillis();
        }
        if (arguments.k == -1) {
            arguments.k = arguments.n / 2;
        }
        
        return arguments;
    }
    
    /**
     * Run the experiments based on parsed arguments.
     * @param args parsed arguments
     * @throws IOException if file operations fail
     */
    private static void runExperiments(Arguments args) throws IOException {
        Random random = new Random(args.seed);
        
        for (int run = 0; run < args.runs; run++) {
            System.out.printf("Run %d/%d for %s with n=%d%n", run + 1, args.runs, args.algorithm, args.n);
            
            Metrics metrics = new Metrics();
            long startTime = System.nanoTime();
            String extra = "-";
            
            try {
                switch (args.algorithm.toLowerCase()) {
                    case "mergesort":
                        runMergeSort(args.n, random, metrics);
                        break;
                    case "quicksort":
                        runQuickSort(args.n, random, metrics);
                        break;
                    case "select":
                        extra = String.valueOf(runSelect(args.n, args.k, random, metrics));
                        break;
                    case "closest":
                        extra = String.valueOf(runClosestPair(args.n, random, metrics));
                        break;
                    default:
                        throw new IllegalArgumentException("Unknown algorithm: " + args.algorithm);
                }
            } catch (Exception e) {
                System.err.println("Error in run " + (run + 1) + ": " + e.getMessage());
                continue;
            }
            
            long endTime = System.nanoTime();
            long executionTime = endTime - startTime;
            
            // Write results to CSV
            String[] row = {
                args.algorithm,
                String.valueOf(args.n),
                String.valueOf(run),
                String.valueOf(args.seed),
                String.valueOf(executionTime),
                String.valueOf(metrics.maxDepth),
                String.valueOf(metrics.comparisons),
                String.valueOf(metrics.copies),
                String.valueOf(metrics.swaps),
                String.valueOf(metrics.allocations),
                extra
            };
            
            CSVWriter.appendRow(Paths.get(args.outputFile), row);
        }
    }
    
    /**
     * Run MergeSort experiment.
     */
    private static void runMergeSort(int n, Random random, Metrics metrics) {
        int[] arr = ArrayUtils.generateRandomIntArray(n, 0, n * 2, random);
        MergeSort.sort(arr, metrics);
    }
    
    /**
     * Run QuickSort experiment.
     */
    private static void runQuickSort(int n, Random random, Metrics metrics) {
        int[] arr = ArrayUtils.generateRandomIntArray(n, 0, n * 2, random);
        QuickSort.sort(arr, metrics);
    }
    
    /**
     * Run DeterministicSelect experiment.
     */
    private static int runSelect(int n, int k, Random random, Metrics metrics) {
        int[] arr = ArrayUtils.generateRandomIntArray(n, 0, n * 2, random);
        return DeterministicSelect.select(arr, k, metrics);
    }
    
    /**
     * Run ClosestPair experiment.
     */
    private static double runClosestPair(int n, Random random, Metrics metrics) {
        ArrayUtils.Point[] points = ArrayUtils.generateRandomPoints(n, random);
        return ClosestPair.closestPair(points, metrics);
    }
    
    /**
     * Container class for parsed arguments.
     */
    private static class Arguments {
        String algorithm;
        int n;
        int runs;
        String outputFile;
        long seed = 0;
        int k = -1;
        boolean jmh = false;
    }
}

