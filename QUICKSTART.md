# Quick Start Guide

## Prerequisites
- Java 11 or 17+ (Java 24 also works)
- Python 3.7+ with matplotlib and numpy (for plotting)

## Quick Test (No Maven Required)

1. **Compile the project:**
   ```bash
   mkdir -p target/classes
   javac -d target/classes -cp src/main/java src/main/java/utils/*.java src/main/java/algorithms/*.java
   ```

2. **Run a simple test:**
   ```bash
   java -cp target/classes algorithms.Main --algo mergesort --n 1000 --runs 3 --out results/test.csv
   ```

3. **Check the results:**
   ```bash
   cat results/test.csv
   ```

## Full Experiment Suite

Run the complete experiment suite:
```bash
./run_experiments.sh
```

This will:
- Test all algorithms with various input sizes
- Generate CSV files with performance data
- Create plots (if Python dependencies are available)

## Individual Algorithm Tests

### MergeSort
```bash
java -cp target/classes algorithms.Main --algo mergesort --n 10000 --runs 5 --out results/mergesort.csv
```

### QuickSort
```bash
java -cp target/classes algorithms.Main --algo quicksort --n 10000 --runs 5 --out results/quicksort.csv
```

### DeterministicSelect
```bash
java -cp target/classes algorithms.Main --algo select --n 10000 --runs 5 --k 5000 --out results/select.csv
```

### ClosestPair
```bash
java -cp target/classes algorithms.Main --algo closest --n 1000 --runs 5 --out results/closest.csv
```

## Generate Plots

If you have Python with matplotlib and numpy:
```bash
python3 tools/plot_results.py results/combined_results.csv -o results/plots
```

## Run Tests

If you have Maven:
```bash
mvn test
```

## Expected Output

The experiments will generate CSV files with columns:
- `algo`: Algorithm name
- `n`: Input size
- `run`: Run number
- `time_ns`: Execution time in nanoseconds
- `max_depth`: Maximum recursion depth
- `comparisons`: Number of comparisons
- `copies`: Number of array copies
- `swaps`: Number of swaps
- `allocations`: Number of memory allocations
- `extra`: Algorithm-specific result

## Troubleshooting

- **Out of memory**: Use `-Xmx4g` flag with java
- **No Python plots**: Install with `pip3 install matplotlib numpy`
- **Compilation errors**: Make sure you're using Java 11+ and have all source files

## Project Structure

```
Assignment1/
├── src/main/java/algorithms/    # Algorithm implementations
├── src/main/java/utils/         # Utility classes
├── src/test/java/algorithms/    # Unit tests
├── tools/plot_results.py        # Python plotting script
├── run_experiments.sh           # Experiment runner
└── README.md                    # Full documentation
```
