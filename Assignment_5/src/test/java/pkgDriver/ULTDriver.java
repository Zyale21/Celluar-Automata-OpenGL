//Zyale Brown-Sanger
//Section 10
//FALL 2025
package pkgDriver;

import pkgSlUtils.*;
import static pkgDriver.ULTResult.*;
import java.io.*;

public class ULTDriver {
    final static boolean ULT_DEBUG = false;

    // Main method to run all tests
    public static void main(String[] args) {
        // Redirect System.out to both console and file
        PrintStream originalOut = System.out;
        PrintStream fileOut = null;
        PrintStream teeOut = null;

        try {
            fileOut = new PrintStream(new FileOutputStream("OutULTOutput.txt"));
            teeOut = new TeeStream(originalOut, fileOut);
            System.setOut(teeOut);

            System.out.println("=== Running ULT Tests ===\n");

            int passed = 0;
            int failed = 0;

            if (SlPingPongArrayTest.ULT_200())
                passed++;
            else
                failed++;
            if (SlPingPongArrayTest.ULT_220())
                passed++;
            else
                failed++;
            if (SlPingPongArrayTest.ULT_240())
                passed++;
            else
                failed++;

            // Tests wanted for passing the assignment
            if (SlPingPongArrayTest.ULT_200())
                passed++;
            else
                failed++;
            if (SlPingPongArrayTest.ULT_220())
                passed++;
            else
                failed++;
            if (SlPingPongArrayTest.ULT_240())
                passed++;
            else
                failed++;

            // Run all SlIntArray tests
            System.out.println("--- SlIntArray Tests ---");
            if (ULT_100())
                passed++;
            else
                failed++;
            if (ULT_101())
                passed++;
            else
                failed++;
            if (ULT_102())
                passed++;
            else
                failed++;
            if (ULT_103())
                passed++;
            else
                failed++;

            // Run neighbor tests
            System.out.println("\n--- Neighbor Tests ---");
            if (ULT_110())
                passed++;
            else
                failed++;
            if (ULT_111())
                passed++;
            else
                failed++;
            if (ULT_112())
                passed++;
            else
                failed++;
            if (ULT_113())
                passed++;
            else
                failed++;
            if (ULT_114())
                passed++;
            else
                failed++;

            // Run SlPingPongArray tests
            System.out.println("\n--- SlPingPongArray Tests ---");
            if (ULT_120())
                passed++;
            else
                failed++;
            if (ULT_121())
                passed++;
            else
                failed++;
            if (ULT_122())
                passed++;
            else
                failed++;
            if (ULT_123())
                passed++;
            else
                failed++;

            // Run neighbor sum tests
            System.out.println("\n--- Neighbor Sum Tests ---");
            if (ULT_130())
                passed++;
            else
                failed++;
            if (ULT_131())
                passed++;
            else
                failed++;
            if (ULT_132())
                passed++;
            else
                failed++;
            if (ULT_133())
                passed++;
            else
                failed++;

            // Run random array tests
            System.out.println("\n--- SlRandomArray Tests ---");
            if (ULT_140())
                passed++;
            else
                failed++;
            if (ULT_141())
                passed++;
            else
                failed++;
            if (ULT_142())
                passed++;
            else
                failed++;

            // Run SIRCPair test
            System.out.println("\n--- SIRCPair Tests ---");
            if (ULT_150())
                passed++;
            else
                failed++;

            // Run integration tests
            System.out.println("\n--- Integration Tests ---");
            if (ULT_160())
                passed++;
            else
                failed++;
            if (ULT_161())
                passed++;
            else
                failed++;

            // Print summary
            System.out.println("\n=== Test Summary ===");
            System.out.println("Passed: " + passed);
            System.out.println("Failed: " + failed);
            System.out.println("Total:  " + (passed + failed));
            System.out.println("Success Rate: " + String.format("%.1f%%", (100.0 * passed / (passed + failed))));

        } catch (Exception ex) {
            ex.printStackTrace();
            System.err.println("Driver failed: " + ex.getMessage());
            System.exit(1);
        } finally {
            // Restore original System.out
            if (teeOut != null) {
                System.setOut(originalOut);
            }
            if (fileOut != null) {
                fileOut.close();
            }
        }
    }

    // Helper class to write to both console and file
    static class TeeStream extends PrintStream {
        private final PrintStream second;

        public TeeStream(PrintStream main, PrintStream second) {
            super(main);
            this.second = second;
        }

        @Override
        public void write(byte[] buf, int off, int len) {
            super.write(buf, off, len);
            second.write(buf, off, len);
        }

        @Override
        public void flush() {
            super.flush();
            second.flush();
        }

        @Override
        public void close() {
            super.close();
            second.close();
        }
    }

    // Test SlIntArray basic construction and initialization
    public static boolean ULT_100() {
        boolean retVal = true;
        SlIntArray arr = new SlIntArray(5, 5);

        if (arr.NUM_ROWS != 5 || arr.NUM_COLS != 5) {
            retVal = false;
        }

        // Check default values are 0
        for (int r = 0; r < 5 && retVal; r++) {
            for (int c = 0; c < 5 && retVal; c++) {
                if (arr.arrayData[r][c] != 0) {
                    retVal = false;
                }
            }
        }

        return returnTestResult("ULT_100", retVal);
    }

    // Test SlIntArray fill method
    public static boolean ULT_101() {
        boolean retVal = true;
        SlIntArray arr = new SlIntArray(4, 6);
        arr.fill(42);

        for (int r = 0; r < 4 && retVal; r++) {
            for (int c = 0; c < 6 && retVal; c++) {
                if (arr.arrayData[r][c] != 42) {
                    retVal = false;
                }
            }
        }

        return returnTestResult("ULT_101", retVal);
    }

    // Test SlIntArray inBounds method
    public static boolean ULT_102() {
        boolean retVal = true;
        SlIntArray arr = new SlIntArray(10, 10);

        // Valid bounds
        if (!arr.inBounds(0, 0))
            retVal = false;
        if (!arr.inBounds(9, 9))
            retVal = false;
        if (!arr.inBounds(5, 5))
            retVal = false;

        // Invalid bounds
        if (arr.inBounds(-1, 0))
            retVal = false;
        if (arr.inBounds(0, -1))
            retVal = false;
        if (arr.inBounds(10, 0))
            retVal = false;
        if (arr.inBounds(0, 10))
            retVal = false;
        if (arr.inBounds(10, 10))
            retVal = false;

        return returnTestResult("ULT_102", retVal);
    }

    // Test SlIntArray getClone method
    public static boolean ULT_103() {
        boolean retVal = true;
        SlIntArray arr = new SlIntArray(3, 3);

        // Set some values
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                arr.arrayData[r][c] = r * 3 + c;
            }
        }

        int[][] clone = arr.getClone();

        // Verify values match
        for (int r = 0; r < 3 && retVal; r++) {
            for (int c = 0; c < 3 && retVal; c++) {
                if (clone[r][c] != arr.arrayData[r][c]) {
                    retVal = false;
                }
            }
        }

        // Verify it's a deep copy (modify clone shouldn't affect original)
        clone[0][0] = 999;
        if (arr.arrayData[0][0] == 999) {
            retVal = false;
        }

        return returnTestResult("ULT_103", retVal);
    }

    // Test getNearestNeighborsArray for center cell
    public static boolean ULT_110() {
        boolean retVal = true;
        SlIntArray arr = new SlIntArray(5, 5);

        SlRCPair[] neighbors = arr.getNearestNeighborsArray(2, 2);

        // Center cell should have 8 neighbors
        if (neighbors.length != 8) {
            retVal = false;
        }

        return returnTestResult("ULT_110", retVal);
    }

    // Test getNearestNeighborsArray for corner cell
    public static boolean ULT_111() {
        boolean retVal = true;
        SlIntArray arr = new SlIntArray(5, 5);

        SlRCPair[] neighbors = arr.getNearestNeighborsArray(0, 0);

        // Corner cell should have 3 neighbors
        if (neighbors.length != 3) {
            retVal = false;
        }

        return returnTestResult("ULT_111", retVal);
    }

    // Test getNearestNeighborsArray for edge cell
    public static boolean ULT_112() {
        boolean retVal = true;
        SlIntArray arr = new SlIntArray(5, 5);

        SlRCPair[] neighbors = arr.getNearestNeighborsArray(0, 2);

        // Edge cell should have 5 neighbors
        if (neighbors.length != 5) {
            retVal = false;
        }

        return returnTestResult("ULT_112", retVal);
    }

    // Test getNextNearestNeighborArray for center cell
    public static boolean ULT_113() {
        boolean retVal = true;
        SlIntArray arr = new SlIntArray(7, 7);

        SlRCPair[] neighbors = arr.getNextNearestNeighborArray(3, 3);

        // Center cell at distance 2 should have 16 neighbors
        if (neighbors.length != 16) {
            retVal = false;
        }

        return returnTestResult("ULT_113", retVal);
    }

    // Test getNextNearestNeighborArray for corner cell
    public static boolean ULT_114() {
        boolean retVal = true;
        SlIntArray arr = new SlIntArray(7, 7);

        SlRCPair[] neighbors = arr.getNextNearestNeighborArray(0, 0);

        // Corner cell at distance 2 should have 5 neighbors
        if (neighbors.length != 5) {
            retVal = false;
        }

        return returnTestResult("ULT_114", retVal);
    }

    // Test SlPingPongArray basic construction
    public static boolean ULT_120() {
        boolean retVal = true;
        SlPingPongArray ppa = new SlPingPongArray(8, 8);

        if (ppa.NUM_ROWS != 8 || ppa.NUM_COLS != 8) {
            retVal = false;
        }

        if (ppa.cellArrayA == null || ppa.cellArrayB == null) {
            retVal = false;
        }

        if (ppa.liveCellArray != ppa.cellArrayA) {
            retVal = false;
        }

        if (ppa.nextCellArray != ppa.cellArrayB) {
            retVal = false;
        }

        return returnTestResult("ULT_120", retVal);
    }

    // Test SlPingPongArray swap functionality
    public static boolean ULT_121() {
        boolean retVal = true;
        SlPingPongArray ppa = new SlPingPongArray(5, 5);

        SlIntArray originalLive = ppa.liveCellArray;
        SlIntArray originalNext = ppa.nextCellArray;

        ppa.swapLiveAndNext();

        if (ppa.liveCellArray != originalNext || ppa.nextCellArray != originalLive) {
            retVal = false;
        }

        return returnTestResult("ULT_121", retVal);
    }

    // Test SlPingPongArray setAllCells
    public static boolean ULT_122() {
        boolean retVal = true;
        SlPingPongArray ppa = new SlPingPongArray(4, 4);
        ppa.setAllCells(7);

        for (int r = 0; r < 4 && retVal; r++) {
            for (int c = 0; c < 4 && retVal; c++) {
                if (ppa.cellArrayA.arrayData[r][c] != 7 ||
                        ppa.cellArrayB.arrayData[r][c] != 7) {
                    retVal = false;
                }
            }
        }

        return returnTestResult("ULT_122", retVal);
    }

    // Test setCellAlive and setCellDead
    public static boolean ULT_123() {
        boolean retVal = true;
        SlPingPongArray ppa = new SlPingPongArray(5, 5);

        ppa.setCellAlive(2, 2);
        ppa.setCellDead(3, 3);

        if (ppa.nextCellArray.arrayData[2][2] != SlPingPongArray.ALIVE) {
            retVal = false;
        }

        if (ppa.nextCellArray.arrayData[3][3] != SlPingPongArray.DEAD) {
            retVal = false;
        }

        return returnTestResult("ULT_123", retVal);
    }

    // Test getNNSum with no neighbors
    public static boolean ULT_130() {
        boolean retVal = true;
        SlPingPongArray ppa = new SlPingPongArray(5, 5);
        ppa.setAllCells(SlPingPongArray.DEAD);

        int nnSum = ppa.getNNSum(2, 2);

        if (nnSum != 0) {
            retVal = false;
        }

        return returnTestResult("ULT_130", retVal);
    }

    // Test getNNSum with all neighbors alive
    public static boolean ULT_131() {
        boolean retVal = true;
        SlPingPongArray ppa = new SlPingPongArray(5, 5);
        ppa.setAllCells(SlPingPongArray.ALIVE);

        int nnSum = ppa.getNNSum(2, 2);

        // Center cell with all 8 neighbors alive
        if (nnSum != 8) {
            retVal = false;
        }

        return returnTestResult("ULT_131", retVal);
    }

    // Test getNNSum for corner cell
    public static boolean ULT_132() {
        boolean retVal = true;
        SlPingPongArray ppa = new SlPingPongArray(5, 5);
        ppa.setAllCells(SlPingPongArray.ALIVE);

        int nnSum = ppa.getNNSum(0, 0);

        // Corner cell should have 3 neighbors
        if (nnSum != 3) {
            retVal = false;
        }

        return returnTestResult("ULT_132", retVal);
    }

    // Test getNNSum with specific pattern
    public static boolean ULT_133() {
        boolean retVal = true;
        SlPingPongArray ppa = new SlPingPongArray(5, 5);
        ppa.setAllCells(SlPingPongArray.DEAD);

        // Create a plus pattern around (2,2)
        ppa.liveCellArray.arrayData[1][2] = SlPingPongArray.ALIVE; // top
        ppa.liveCellArray.arrayData[3][2] = SlPingPongArray.ALIVE; // bottom
        ppa.liveCellArray.arrayData[2][1] = SlPingPongArray.ALIVE; // left
        ppa.liveCellArray.arrayData[2][3] = SlPingPongArray.ALIVE; // right

        int nnSum = ppa.getNNSum(2, 2);

        // Should count 4 neighbors
        if (nnSum != 4) {
            retVal = false;
        }

        return returnTestResult("ULT_133", retVal);
    }

    // Test SlRandomArray basic functionality
    public static boolean ULT_140() {
        boolean retVal = true;
        SlRandomArray random = new SlRandomArray(12345);

        int[] arr = { 0, 1, 2, 3, 4 };
        int[] original = arr.clone();

        random.randomizeIntegerArray(arr);

        // Check that array was modified (high probability)
        boolean changed = false;
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] != original[i]) {
                changed = true;
                break;
            }
        }

        // Check all elements still present
        boolean allPresent = true;
        for (int val : original) {
            boolean found = false;
            for (int v : arr) {
                if (v == val) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                allPresent = false;
                break;
            }
        }

        retVal = changed && allPresent;

        return returnTestResult("ULT_140", retVal);
    }

    // Test SlRandomArray getRandomizedIntegerArray
    public static boolean ULT_141() {
        boolean retVal = true;
        SlRandomArray random = new SlRandomArray(54321);

        int[] arr = random.getRandomizedIntegerArray(10);

        if (arr.length != 10) {
            retVal = false;
        }

        // Check all values 0-9 present
        boolean[] present = new boolean[10];
        for (int val : arr) {
            if (val >= 0 && val < 10) {
                present[val] = true;
            }
        }

        for (boolean p : present) {
            if (!p) {
                retVal = false;
                break;
            }
        }

        return returnTestResult("ULT_141", retVal);
    }

    // Test SlRandomArray nextInt
    public static boolean ULT_142() {
        boolean retVal = true;
        SlRandomArray random = new SlRandomArray(99999);

        for (int i = 0; i < 100; i++) {
            int val = random.nextInt(5, 10);
            if (val < 5 || val >= 10) {
                retVal = false;
                break;
            }
        }

        return returnTestResult("ULT_142", retVal);
    }

    // Test SIRCPair record
    public static boolean ULT_150() {
        boolean retVal = true;
        SlRCPair pair = new SlRCPair(3, 7);

        if (pair.row() != 3 || pair.col() != 7) {
            retVal = false;
        }

        return returnTestResult("ULT_150", retVal);
    }

    // Test randomizeViaFisherYatesKnuth produces different results
    public static boolean ULT_160() {
        boolean retVal = true;
        SlPingPongArray ppa = new SlPingPongArray(4, 4);

        // Initialize with sequential values
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                ppa.liveCellArray.arrayData[r][c] = r * 4 + c;
            }
        }

        // Store original
        int[][] original = ppa.liveCellArray.getClone();

        ppa.randomizeViaFisherYatesKnuth();

        // Check that values changed (high probability)
        boolean changed = false;
        for (int r = 0; r < 4 && !changed; r++) {
            for (int c = 0; c < 4; c++) {
                if (ppa.nextCellArray.arrayData[r][c] != original[r][c]) {
                    changed = true;
                    break;
                }
            }
        }

        retVal = changed;

        return returnTestResult("ULT_160", retVal);
    }

    // Test randomizeExisting
    public static boolean ULT_161() {
        boolean retVal = true;
        SlPingPongArray ppa = new SlPingPongArray(3, 3);

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                ppa.liveCellArray.arrayData[r][c] = r * 3 + c;
            }
        }

        int[][] original = ppa.liveCellArray.getClone();

        ppa.randomizeExisting();

        // Check that live array changed
        boolean changed = false;
        for (int r = 0; r < 3 && !changed; r++) {
            for (int c = 0; c < 3; c++) {
                if (ppa.liveCellArray.arrayData[r][c] != original[r][c]) {
                    changed = true;
                    break;
                }
            }
        }

        retVal = changed;

        return returnTestResult("ULT_161", retVal);
    }
}