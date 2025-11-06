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
     * line1: <border> (DEFAULT_VALUE)
     * line2: <rows> <cols>
     * subsequent lines:
     * <row> <colOffset> <v0> <v1> <v2> ... // row number, starting column offset,
     * then values
     * Returns the backing matrix after load.
     */
    public int[][] loadFile(String fileName) {
        try (BufferedReader myReader = new BufferedReader(new FileReader(fileName))) {
            String inputLine;

            // Read DEFAULT_VALUE (border)
            int DEFAULT_VALUE = Integer.parseInt(myReader.readLine().trim());
            int MIN_VALUE = DEFAULT_VALUE;
            int MAX_VALUE = DEFAULT_VALUE;

            // Read dimensions
            inputLine = myReader.readLine();
            int[] rowCol = Arrays.stream(inputLine.split("\\s+"))
                    .mapToInt(Integer::parseInt)
                    .toArray();
            final int NUM_ROWS = rowCol[0];
            final int NUM_COLS = rowCol[1];

            // Resize array if needed (though in our case, arrayData is already initialized)
            // This check is kept for compatibility with the provided format
            if ((NUM_ROWS > arrayData.length) || (NUM_COLS > arrayData[0].length)) {
                try {
                    arrayData = new int[NUM_ROWS][NUM_COLS];
                } catch (OutOfMemoryError e) {
                    arrayData = null;
                }
            }

            // Fill up with default values first: what is not overwritten will be default
            // values
            for (int row = 0; row < arrayData.length; ++row) {
                for (int col = 0; col < arrayData[0].length; ++col) {
                    arrayData[row][col] = DEFAULT_VALUE;
                }
            }

            // Process data lines
            if (arrayData != null) {
                final int ROWNUM_INDEX = 0, COLOFFSET_INDEX = 1;
                int curRow = 0, colOffset = 0;

                while ((inputLine = myReader.readLine()) != null) {
                    inputLine = inputLine.trim();
                    if (inputLine.isEmpty())
                        continue;

                    // Process each inputLine here
                    int[] readRow = Arrays.stream(inputLine.split("\\s+"))
                            .mapToInt(Integer::parseInt)
                            .toArray();

                    curRow = readRow[ROWNUM_INDEX];
                    colOffset = readRow[COLOFFSET_INDEX];

                    int readColOffset = 2; // we start reading data from this column
                    int curWriteCol = colOffset;

                    while (curWriteCol < NUM_COLS && readColOffset < readRow.length) {
                        if (inBounds(curRow, curWriteCol)) {
                            arrayData[curRow][curWriteCol++] = readRow[readColOffset++];
                        } else {
                            break;
                        }
                    }
                }
            }

            return arrayData;
        } catch (IOException e) {
            e.printStackTrace();
            arrayData = null;
            return arrayData;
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