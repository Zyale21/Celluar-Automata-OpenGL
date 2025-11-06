//Zyale Brown-Sanger
//SECTION 10
//FALL 2025
package pkgSlUtils;

import java.io.*;
import java.util.*;

public class SlIntArray {
    public final int NUM_ROWS;
    public final int NUM_COLS;
    public int[][] arrayData;

    public SlIntArray(int rows, int cols) {
        this.NUM_ROWS = rows;
        this.NUM_COLS = cols;
        this.arrayData = new int[rows][cols];
    }

    // ---- utility ----
    public void fill(int value) {
        for (int row = 0; row < NUM_ROWS; row++)
            Arrays.fill(arrayData[row], value);
    }

    public boolean inBounds(int row, int col) {
        return row >= 0 && row < NUM_ROWS && col >= 0 && col < NUM_COLS;
    }

    // ---- I/O ----
    /**
     * Save grid to a file; width controls padding (use 1..3).
     */
    public void saveToFile(String path, int widthIgnored) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            for (int row = 0; row < NUM_ROWS; row++) {
                pw.printf("%3d|-->", row);
                for (int col = 0; col < NUM_COLS; col++)
                    pw.printf(" %4d", arrayData[row][col]);
                pw.println();
            }
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    /** Deep copy of the underlying matrix. */
    public int[][] getClone() {
        int[][] out = new int[NUM_ROWS][NUM_COLS];
        for (int row = 0; row < NUM_ROWS; row++)
            out[row] = Arrays.copyOf(arrayData[row], NUM_COLS);
        return out;
    }

    /**
     * Flatten the current matrix row-major, shuffle with Fisher–Yates using
     * the provided seed, and return the shuffled 1D array.
     */
    public int[] randomizeViaFisherYatesKnuth(int seed) {
        int n = NUM_ROWS * NUM_COLS;
        int[] flat = new int[n];
        int k = 0;
        for (int row = 0; row < NUM_ROWS; row++)
            for (int col = 0; col < NUM_COLS; col++)
                flat[k++] = arrayData[row][col];
        new SlRandomArray(seed).randomizeIntegerArray(flat);
        return flat;
    }

    /**
     * Load from text format:
     * line1: <border>
     * line2: <rows> <cols>
     * subsequent lines:
     * <row> <v0> <v1> ... <v{cols-1}> // full row
     * or <row> <colStart> <v0> <v1> ... // segment
     * Returns the backing matrix after load.
     */
    public int[][] loadFile(String fileName) {
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            // border
            int border = 0;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    border = Integer.parseInt(line.split("\\s+")[0]);
                    break;
                }
            }
            // dims
            int rows = 0, cols = 0;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    String[] p = line.split("\\s+");
                    rows = Integer.parseInt(p[0]);
                    cols = Integer.parseInt(p[1]);
                    break;
                }
            }
            if (rows != NUM_ROWS || cols != NUM_COLS)
                throw new IllegalArgumentException("Dimension mismatch");

            // prefill
            fill(border);

            // payload
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty())
                    continue;
                String[] t = line.split("\\s+");
                int row = Integer.parseInt(t[0]);
                if (!inBounds(row, 0))
                    continue;

                // Segment format: row colStart val1 val2 ...
                // Always treat as segment (row + colStart + values)
                if (t.length > 1) {
                    int colStart = Integer.parseInt(t[1]);
                    for (int i = 2; i < t.length; i++) {
                        int c = colStart + (i - 2);
                        if (inBounds(row, c))
                            arrayData[row][c] = Integer.parseInt(t[i]);
                    }
                }
            }
            return arrayData;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /** 8-neighbor coordinate list (Moore neighborhood) within bounds. */
    public SlRCPair[] getNearestNeighborsArray(int row, int col) {
        java.util.ArrayList<SlRCPair> list = new java.util.ArrayList<>(8);
        for (int dr = -1; dr <= 1; dr++)
            for (int dc = -1; dc <= 1; dc++)
                if (!(dr == 0 && dc == 0) && inBounds(row + dr, col + dc))
                    list.add(new SlRCPair(row + dr, col + dc));
        return list.toArray(new SlRCPair[0]);
    }

    /**
     * "Next-nearest" here: all cells with Chebyshev distance == 2 within bounds.
     */
    public SlRCPair[] getNextNearestNeighborArray(int row, int col) {
        java.util.ArrayList<SlRCPair> list = new java.util.ArrayList<>();
        for (int dr = -2; dr <= 2; dr++) {
            for (int dc = -2; dc <= 2; dc++) {
                if (Math.max(Math.abs(dr), Math.abs(dc)) == 2 && inBounds(row + dr, col + dc))
                    list.add(new SlRCPair(row + dr, col + dc));
            }
        }
        return list.toArray(new SlRCPair[0]);
    }

    public void printArray(String label) {
        if (label != null && !label.isEmpty())
            System.out.println(label);
        for (int row = 0; row < NUM_ROWS; row++) {
            System.out.printf("%3d|-->", row); // row header like " 0|-->"
            for (int col = 0; col < NUM_COLS; col++) {
                System.out.printf(" %4d", arrayData[row][col]); // fixed width cells
            }
            System.out.println();
        }
    }

}