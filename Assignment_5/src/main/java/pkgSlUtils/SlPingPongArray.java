//Zyale Brown-Sanger
//FALL 2025
//LAB_5
//SECTION 10

package pkgSlUtils;

public class SlPingPongArray {

    public static final int DEAD = 0;
    public static final int ALIVE = 1;
    public static final int MIN_VALUE = 0;
    public static final int MAX_VALUE = 1;
    public static final int DEFAULT_VALUE = 0;

    public final int NUM_ROWS;
    public final int NUM_COLS;

    public SlIntArray cellArrayA;
    public SlIntArray cellArrayB;

    public SlIntArray liveCellArray; // points to A or B
    public SlIntArray nextCellArray; // points to the other one

    private final SlRandomArray rand;

    // Basic constructor with defaults
    public SlPingPongArray(int rows, int cols) {
        this.NUM_ROWS = rows;
        this.NUM_COLS = cols;
        initArrays(rows, cols);
        setAllCells(DEFAULT_VALUE);
        rand = new SlRandomArray();
    }

    // Full-control constructor per UML (rows, cols, min, max, default)
    public SlPingPongArray(int rows, int cols, int ranMin, int randMax, int defaultValue) {
        this.NUM_ROWS = rows;
        this.NUM_COLS = cols;
        initArrays(rows, cols);
        setAllCells(defaultValue);
        rand = new SlRandomArray();
    }

    // ---- lifecycle ----
    public void initArrays(int rows, int cols) {
        cellArrayA = new SlIntArray(rows, cols);
        cellArrayB = new SlIntArray(rows, cols);
        liveCellArray = cellArrayA;
        nextCellArray = cellArrayB;
    }

    public void swapLiveAndNext() {
        SlIntArray tmp = liveCellArray;
        liveCellArray = nextCellArray;
        nextCellArray = tmp;
    }

    // ---- operations ----
    public void setAllCells(int v) {
        cellArrayA.fill(v);
        cellArrayB.fill(v);
    }

    public int[][] getLiveCellArray() {
        return liveCellArray.arrayData;
    }

    public void setCell(int row, int col, int value) {
        if (liveCellArray != null && liveCellArray.inBounds(row, col)) {
            liveCellArray.arrayData[row][col] = value;
        }
        if (nextCellArray != null && nextCellArray.inBounds(row, col)) {
            nextCellArray.arrayData[row][col] = value;
        }
    }

    public void setCellAlive(int row, int col) {
        setCell(row, col, ALIVE);
    }

    public void setCellDead(int row, int col) {
        setCell(row, col, DEAD);
    }

    /** Count of ALIVE neighbors in the 8-neighborhood. */
    public int getNNSum(int row, int col) {
        int count = 0;
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) {
                    continue;
                }
                int rr = row + dr;
                int cc = col + dc;
                if (rr < 0) {
                    rr += NUM_ROWS;
                } else if (rr >= NUM_ROWS) {
                    rr -= NUM_ROWS;
                }
                if (cc < 0) {
                    cc += NUM_COLS;
                } else if (cc >= NUM_COLS) {
                    cc -= NUM_COLS;
                }
                if (liveCellArray.arrayData[rr][cc] != DEAD) {
                    count++;
                }
            }
        }
        return count;
    }

    /** Flatten, shuffle, write into NEXT (row-major). */
    public void randomizeViaFisherYatesKnuth() {
        int n = NUM_ROWS * NUM_COLS;
        int[] flat = new int[n];
        int k = 0;
        for (int row = 0; row < NUM_ROWS; row++)
            for (int col = 0; col < NUM_COLS; col++)
                flat[k++] = liveCellArray.arrayData[row][col];
        rand.randomizeIntegerArray(flat);
        k = 0;
        for (int r = 0; r < NUM_ROWS; r++)
            for (int c = 0; c < NUM_COLS; c++)
                nextCellArray.arrayData[r][c] = flat[k++];
    }

    /** Convenience: randomize into NEXT then promote. */
    public void randomizeExisting() {
        randomizeViaFisherYatesKnuth();
        swapLiveAndNext();
    }

    // ---- I/O ----
    public void printArray() {
        liveCellArray.printArray(null);
    }

    public void printArray(String label) {
        liveCellArray.printArray(label);
    }

    public void printArrayToFile(String path) {
        liveCellArray.saveToFile(path, 1);
    }

    public void save(String path) {
        printArrayToFile(path);
    }

    public void loadFile(String fileName) {
        liveCellArray.loadFile(fileName);
        // keep NEXT aligned with DEFAULT_VALUE so future steps can write into it
        nextCellArray.fill(DEFAULT_VALUE);
    }
}