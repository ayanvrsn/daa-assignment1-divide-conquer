#!/usr/bin/env python3
"""
Simple plotting script that works without matplotlib.
Creates basic text-based charts and saves data for manual plotting.
"""

import csv
import sys
import os
from collections import defaultdict

def read_csv_data(csv_file):
    """Read CSV data and organize by algorithm."""
    data = defaultdict(list)
    
    try:
        with open(csv_file, 'r') as f:
            reader = csv.DictReader(f)
            for row in reader:
                algo = row['algo']
                data[algo].append({
                    'n': int(row['n']),
                    'time_ns': int(row['time_ns']),
                    'max_depth': int(row['max_depth']),
                    'comparisons': int(row['comparisons']),
                    'copies': int(row['copies']),
                    'swaps': int(row['swaps']),
                    'allocations': int(row['allocations'])
                })
    except FileNotFoundError:
        print(f"Error: File {csv_file} not found")
        sys.exit(1)
    except Exception as e:
        print(f"Error reading CSV file: {e}")
        sys.exit(1)
    
    return data

def aggregate_data(data):
    """Aggregate data by algorithm and n."""
    aggregated = {}
    
    for algo, runs in data.items():
        by_n = defaultdict(list)
        for run in runs:
            by_n[run['n']].append(run)
        
        aggregated[algo] = {}
        for n, runs_for_n in by_n.items():
            times = [r['time_ns'] for r in runs_for_n]
            depths = [r['max_depth'] for r in runs_for_n]
            comparisons = [r['comparisons'] for r in runs_for_n]
            
            aggregated[algo][n] = {
                'time_mean': sum(times) / len(times),
                'time_std': (sum((t - sum(times)/len(times))**2 for t in times) / len(times))**0.5,
                'depth_mean': sum(depths) / len(depths),
                'comparisons_mean': sum(comparisons) / len(comparisons)
            }
    
    return aggregated

def create_text_chart(data, title, x_label, y_label, value_key):
    """Create a simple text-based chart."""
    print(f"\n{title}")
    print("=" * len(title))
    print(f"{x_label:>10} | {y_label:>15}")
    print("-" * 30)
    
    for algo, algo_data in data.items():
        print(f"\n{algo}:")
        for n in sorted(algo_data.keys()):
            value = algo_data[n][value_key]
            print(f"{n:>10} | {value:>15.2f}")

def save_plot_data(data, output_dir):
    """Save data in formats suitable for external plotting tools."""
    os.makedirs(output_dir, exist_ok=True)
    
    # Save time vs n data
    with open(os.path.join(output_dir, 'time_vs_n.csv'), 'w') as f:
        f.write("algorithm,n,time_ns_mean,time_ns_std\n")
        for algo, algo_data in data.items():
            for n in sorted(algo_data.keys()):
                f.write(f"{algo},{n},{algo_data[n]['time_mean']:.2f},{algo_data[n]['time_std']:.2f}\n")
    
    # Save comparisons vs n data
    with open(os.path.join(output_dir, 'comparisons_vs_n.csv'), 'w') as f:
        f.write("algorithm,n,comparisons_mean\n")
        for algo, algo_data in data.items():
            for n in sorted(algo_data.keys()):
                f.write(f"{algo},{n},{algo_data[n]['comparisons_mean']:.2f}\n")
    
    # Save depth vs n data
    with open(os.path.join(output_dir, 'depth_vs_n.csv'), 'w') as f:
        f.write("algorithm,n,depth_mean\n")
        for algo, algo_data in data.items():
            for n in sorted(algo_data.keys()):
                f.write(f"{algo},{n},{algo_data[n]['depth_mean']:.2f}\n")
    
    print(f"\nData files saved to {output_dir}/:")
    print("  - time_vs_n.csv")
    print("  - comparisons_vs_n.csv") 
    print("  - depth_vs_n.csv")
    print("\nYou can import these into Excel, Google Sheets, or any plotting tool.")

def main():
    if len(sys.argv) != 2:
        print("Usage: python3 simple_plot.py <csv_file>")
        sys.exit(1)
    
    csv_file = sys.argv[1]
    output_dir = "results/plot_data"
    
    print(f"Reading data from {csv_file}...")
    data = read_csv_data(csv_file)
    
    print("Aggregating data...")
    aggregated_data = aggregate_data(data)
    
    print("Creating text charts...")
    create_text_chart(aggregated_data, "Execution Time vs Input Size", "n", "Time (ns)", "time_mean")
    create_text_chart(aggregated_data, "Comparisons vs Input Size", "n", "Comparisons", "comparisons_mean")
    create_text_chart(aggregated_data, "Recursion Depth vs Input Size", "n", "Max Depth", "depth_mean")
    
    print("\nSaving plot data...")
    save_plot_data(aggregated_data, output_dir)
    
    print("\n=== Analysis Complete ===")
    print("Text charts displayed above.")
    print("CSV files saved for external plotting tools.")

if __name__ == '__main__':
    main()
