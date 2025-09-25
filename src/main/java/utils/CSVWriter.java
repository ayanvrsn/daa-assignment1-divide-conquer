package utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;

/**
 * Utility class for writing CSV files with proper escaping.
 */
public class CSVWriter {
    
    private static final String CSV_HEADER = "algo,n,run,seed,time_ns,max_depth,comparisons,copies,swaps,allocations,extra";
    
    /**
     * Write CSV header to the specified file.
     * @param path the file path
     * @throws IOException if writing fails
     */
    public static void writeHeader(Path path) throws IOException {
        Files.write(path, Arrays.asList(CSV_HEADER), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
    
    /**
     * Append a row to the CSV file.
     * @param path the file path
     * @param columns the column values
     * @throws IOException if writing fails
     */
    public static void appendRow(Path path, String[] columns) throws IOException {
        String escapedRow = escapeCSVRow(columns);
        Files.write(path, Arrays.asList(escapedRow), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
    
    /**
     * Escape CSV values properly.
     * @param values the values to escape
     * @return escaped CSV row
     */
    private static String escapeCSVRow(String[] values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(",");
            }
            String value = values[i];
            if (value == null) {
                value = "";
            }
            
            // Escape quotes and wrap in quotes if contains comma, quote, or newline
            if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
                value = "\"" + value.replace("\"", "\"\"") + "\"";
            }
            sb.append(value);
        }
        return sb.toString();
    }
    
    /**
     * Create the results directory if it doesn't exist.
     * @param path the path to create
     * @throws IOException if directory creation fails
     */
    public static void createResultsDirectory(Path path) throws IOException {
        Path parent = path.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
    }
}

