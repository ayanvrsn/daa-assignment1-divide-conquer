# DAA Assignment 1 - Divide & Conquer Algorithms

This project implements and analyzes four fundamental divide-and-conquer algorithms with comprehensive performance metrics, testing, and visualization.

## Algorithms Implemented

### 1. MergeSort
- **Time Complexity**: O(n log n) worst-case, average-case, and best-case
- **Space Complexity**: O(n)
- **Optimizations**:
  - Reusable buffer to avoid repeated allocations
  - Cutoff to insertion sort for small arrays (CUTOFF = 16)
  - Skip merge if already sorted (check if `arr[mid] <= arr[mid+1]`)

### 2. QuickSort
- **Time Complexity**: O(n log n) average-case, O(n²) worst-case
- **Space Complexity**: O(log n) average-case, O(n) worst-case
- **Optimizations**:
  - Randomized pivot selection
  - Tail recursion elimination (iterative processing of larger partition)
  - 3-way partitioning (Dutch National Flag) for handling duplicates

### 3. DeterministicSelect (Median-of-Medians)
- **Time Complexity**: O(n) worst-case
- **Space Complexity**: O(log n)
- **Features**:
  - Group size of 5 for median-of-medians
  - In-place partitioning
  - Guaranteed O(n) performance

### 4. ClosestPair
- **Time Complexity**: O(n log n)
- **Space Complexity**: O(n)
- **Features**:
  - Optimal divide-and-conquer approach
  - Strip optimization (check only 7 neighbors)
  - Handles degenerate cases (duplicate points, collinear points)

## Project Structure

```
Assignment1/
├── pom.xml                          # Maven configuration
├── README.md                        # This file
├── .gitignore                       # Git ignore rules
├── .github/
│   └── workflows/
│       └── ci.yml                   # GitHub Actions CI
├── src/
│   ├── main/
│   │   └── java/
│   │       ├── algorithms/
│   │       │   ├── Main.java        # CLI interface
│   │       │   ├── MergeSort.java   # MergeSort implementation
│   │       │   ├── QuickSort.java   # QuickSort implementation
│   │       │   ├── DeterministicSelect.java  # Median-of-medians select
│   │       │   └── ClosestPair.java # Closest pair algorithm
│   │       └── utils/
│   │           ├── Metrics.java     # Performance metrics tracking
│   │           ├── CSVWriter.java   # CSV output utilities
│   │           └── ArrayUtils.java  # Array operations and data generation
│   └── test/
│       └── java/
│           └── algorithms/
│               ├── MergeSortTest.java
│               ├── QuickSortTest.java
│               ├── DeterministicSelectTest.java
│               └── ClosestPairTest.java
└── tools/
    └── plot_results.py              # Python script for generating plots
```

## Building and Running

### Prerequisites
- Java 17 (or Java 11)
- Maven 3.6+
- Python 3.7+ with matplotlib and numpy (for plotting)

### Build the Project
```bash
mvn clean package
```

### Run Tests
```bash
mvn test
```

### Run Experiments

#### Basic Usage
```bash
java -cp target/classes algorithms.Main --algo <algorithm> --n <size> --runs <runs> --out <output.csv>
```

#### Examples
```bash
# MergeSort with 100,000 elements, 5 runs
java -cp target/classes algorithms.Main --algo mergesort --n 100000 --runs 5 --out results/mergesort.csv

# QuickSort with 50,000 elements, 3 runs
java -cp target/classes algorithms.Main --algo quicksort --n 50000 --runs 3 --out results/quicksort.csv

# DeterministicSelect with k=5000
java -cp target/classes algorithms.Main --algo select --n 10000 --runs 5 --k 5000 --out results/select.csv

# ClosestPair with 2000 points
java -cp target/classes algorithms.Main --algo closest --n 2000 --runs 5 --out results/closest.csv
```

#### Command Line Options
- `--algo <algorithm>`: Algorithm to run (mergesort, quicksort, select, closest)
- `--n <size>`: Input size
- `--runs <runs>`: Number of runs per experiment
- `--out <file>`: Output CSV file path
- `--seed <seed>`: Random seed (optional, defaults to current time)
- `--k <index>`: Index for select algorithm (optional, defaults to n/2)
- `--jmh`: Enable JMH benchmarking (future feature)

### Generate Plots
```bash
python3 tools/plot_results.py results/experiment.csv -o results/plots
```

## Performance Analysis

### Theoretical Complexity Analysis

#### MergeSort
- **Recurrence**: T(n) = 2T(n/2) + O(n)
- **Master Theorem**: Case 2 (a = 2, b = 2, f(n) = O(n))
- **Solution**: T(n) = O(n log n)

#### QuickSort
- **Average Case**: T(n) = T(n/2) + T(n/2) + O(n) = O(n log n)
- **Worst Case**: T(n) = T(n-1) + O(n) = O(n²)
- **Expected depth**: O(log n) due to randomization

#### DeterministicSelect
- **Recurrence**: T(n) = T(n/5) + T(7n/10) + O(n)
- **Akra-Bazzi**: p = 1, solution is O(n)
- **Group size 5**: Optimal balance between recursion depth and overhead

#### ClosestPair
- **Recurrence**: T(n) = 2T(n/2) + O(n)
- **Master Theorem**: Case 2, solution O(n log n)
- **Strip optimization**: O(n) work in combine step

### Expected Performance Ranges

| Algorithm | n = 2^10 | n = 2^12 | n = 2^14 | n = 2^16 | n = 2^18 | n = 2^20 |
|-----------|----------|----------|----------|----------|----------|----------|
| MergeSort | ~1ms     | ~4ms     | ~16ms    | ~64ms    | ~256ms   | ~1s      |
| QuickSort | ~1ms     | ~4ms     | ~16ms    | ~64ms    | ~256ms   | ~1s      |
| Select    | ~0.5ms   | ~2ms     | ~8ms     | ~32ms    | ~128ms   | ~512ms   |
| ClosestPair| ~2ms    | ~8ms     | ~32ms    | ~128ms   | ~512ms   | ~2s      |

## CSV Output Format

The experiments generate CSV files with the following columns:

```csv
algo,n,run,seed,time_ns,max_depth,comparisons,copies,swaps,allocations,extra
mergesort,65536,0,42,123456789,18,1234567,987654,0,1,"-"
quicksort,65536,0,42,98765432,16,1234567,0,654321,1,"-"
select,65536,0,42,54321098,12,1234567,1234567,0,1,"32768"
closest,65536,0,42,234567890,20,1234567,1234567,0,2,"123.456"
```

- `algo`: Algorithm name
- `n`: Input size
- `run`: Run number (0-based)
- `seed`: Random seed used
- `time_ns`: Execution time in nanoseconds
- `max_depth`: Maximum recursion depth
- `comparisons`: Number of comparisons performed
- `copies`: Number of array element copies
- `swaps`: Number of swaps performed
- `allocations`: Number of memory allocations
- `extra`: Algorithm-specific result (selected value for select, distance for closest)

## Testing

The project includes comprehensive unit tests for all algorithms:

- **Correctness tests**: Verify algorithms produce correct results
- **Edge case tests**: Empty arrays, single elements, duplicates, etc.
- **Performance tests**: Large arrays, worst-case patterns
- **Metrics tests**: Verify proper tracking of operations

Run tests with:
```bash
mvn test
```

## Troubleshooting

### Out of Memory (OOM) Errors
- **Problem**: Large input sizes cause heap exhaustion
- **Solution**: Increase heap size with `-Xmx` flag:
  ```bash
  java -Xmx4g -cp target/classes algorithms.Main --algo mergesort --n 1000000 --runs 1 --out results/large.csv
  ```

### GC Spikes
- **Problem**: Frequent garbage collection affects timing measurements
- **Solution**: Use `-XX:+UseG1GC` and `-XX:MaxGCPauseMillis=200`:
  ```bash
  java -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -cp target/classes algorithms.Main ...
  ```

### Very Long Execution Times
- **Problem**: Algorithms taking too long for large inputs
- **Solution**: 
  - Reduce input size (`--n`)
  - Use fewer runs (`--runs`)
  - For closest pair, limit n ≤ 200,000 due to O(n²) brute force verification

### Python Plotting Issues
- **Problem**: Missing matplotlib or numpy
- **Solution**: Install dependencies:
  ```bash
  pip3 install matplotlib numpy
  ```

## Git Workflow

### Recommended Commit Structure
1. `init: maven skeleton, pom, readme`
2. `feat(metrics): Metrics + CSVWriter + ArrayUtils skeleton`
3. `feat(mergesort): MergeSort + tests`
4. `feat(quicksort): QuickSort + tests`
5. `feat(select): DeterministicSelect + tests`
6. `feat(closest): ClosestPair + tests`
7. `feat(cli): Main + examples + CSV output`
8. `docs: README + plot script`
9. `ci: add GitHub Actions`
10. `release: v1.0`

### Branching Strategy
- `main`: Production-ready code
- `develop`: Integration branch
- `feature/*`: Feature development
- `hotfix/*`: Critical bug fixes

## Continuous Integration

GitHub Actions automatically:
- Runs unit tests on every push and PR
- Validates code compilation
- Ensures all tests pass before merging

## Future Enhancements

- [ ] JMH microbenchmarking integration
- [ ] Parallel algorithm implementations
- [ ] Memory usage profiling
- [ ] Interactive web-based visualization
- [ ] Additional sorting algorithms (HeapSort, RadixSort)
- [ ] Cache-aware algorithm variants

## License

This project is part of a Design and Analysis of Algorithms course assignment.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## Contact

For questions or issues, please open a GitHub issue or contact the course instructor.

