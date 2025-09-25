#!/bin/bash

echo "=== DAA Assignment 1 - Algorithm Experiments ==="
echo

# Create results directory
mkdir -p results

# Check if Maven is available
if command -v mvn &> /dev/null; then
    echo "Using Maven to build project..."
    mvn clean compile -q
    CLASSPATH="target/classes"
else
    echo "Maven not found, using direct compilation..."
    # Compile Java files directly
    mkdir -p target/classes
    javac -d target/classes -cp src/main/java src/main/java/utils/*.java src/main/java/algorithms/*.java
    CLASSPATH="target/classes"
fi

echo "Running experiments..."
echo

# Test different algorithms with various sizes
SIZES=(1024 4096 16384 65536 262144)
RUNS=3

echo "1. MergeSort experiments..."
for size in "${SIZES[@]}"; do
    echo "  Testing n=$size..."
    java -cp $CLASSPATH algorithms.Main --algo mergesort --n $size --runs $RUNS --out results/mergesort_${size}.csv
done

echo
echo "2. QuickSort experiments..."
for size in "${SIZES[@]}"; do
    echo "  Testing n=$size..."
    java -cp $CLASSPATH algorithms.Main --algo quicksort --n $size --runs $RUNS --out results/quicksort_${size}.csv
done

echo
echo "3. DeterministicSelect experiments..."
for size in "${SIZES[@]}"; do
    echo "  Testing n=$size..."
    java -cp $CLASSPATH algorithms.Main --algo select --n $size --runs $RUNS --k $((size/2)) --out results/select_${size}.csv
done

echo
echo "4. ClosestPair experiments (smaller sizes due to O(n^2) verification)..."
CLOSEST_SIZES=(100 500 1000 2000 5000)
for size in "${CLOSEST_SIZES[@]}"; do
    echo "  Testing n=$size..."
    java -cp $CLASSPATH algorithms.Main --algo closest --n $size --runs $RUNS --out results/closest_${size}.csv
done

echo
echo "5. Combining results..."
# Combine all results into one file
echo "algo,n,run,seed,time_ns,max_depth,comparisons,copies,swaps,allocations,extra" > results/combined_results.csv
for file in results/*.csv; do
    if [[ "$file" != "results/combined_results.csv" ]]; then
        tail -n +2 "$file" >> results/combined_results.csv
    fi
done

echo
echo "6. Generating plots (if Python is available)..."
if command -v python3 &> /dev/null; then
    if python3 -c "import matplotlib, numpy" 2>/dev/null; then
        echo "  Creating plots..."
        python3 tools/plot_results.py results/combined_results.csv -o results/plots
        echo "  Plots saved to results/plots/"
    else
        echo "  Python matplotlib/numpy not available, skipping plots"
        echo "  Install with: pip3 install matplotlib numpy"
    fi
else
    echo "  Python3 not available, skipping plots"
fi

echo
echo "=== Experiments Complete ==="
echo "Results saved in results/ directory"
echo "Check results/combined_results.csv for all data"

