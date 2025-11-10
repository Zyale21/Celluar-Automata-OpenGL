//Zyale Brown-Sanger
//FALL 2025
//LAB_5
//SECTION 10
// Conway's Game of Life state container built on top of SlPingPongArray
package pkgSlUtils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;

public class SlGoLArray {
    private SlPingPongArray pingPong;

    public SlGoLArray(int rows, int cols) {
        this.pingPong = new SlPingPongArray(rows, cols);
    }

    /**
     * Read dimensions from file and reallocate array if needed.
     * This allows the array to resize to match the input file dimensions.
     */
    public static int[] readFileDimensions(String fileName) {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            // Skip first line (DEFAULT_VALUE)
            reader.readLine();

            // Read dimensions line
            String dimLine = reader.readLine();
            if (dimLine != null) {
                int[] rowCol = Arrays.stream(dimLine.trim().split("\\s+"))
                        .mapToInt(Integer::parseInt)
                        .toArray();
                if (rowCol.length >= 2) {
                    return new int[] { rowCol[0], rowCol[1] };
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null; // Failed to read dimensions
    }

    /**
     * Advance one tick using classic GoL rules (Moore neighborhood).
     * Reads from LIVE, writes to NEXT, then swaps to make NEXT live.
     */
    public void onTickUpdate() {
        for (int r = 0; r < pingPong.NUM_ROWS; r++) {
            for (int c = 0; c < pingPong.NUM_COLS; c++) {
                int neighbors = pingPong.getNNSum(r, c);
                boolean isAlive = pingPong.liveCellArray.arrayData[r][c] != SlPingPongArray.DEAD;
                boolean willLive = (isAlive && (neighbors == 2 || neighbors == 3)) || (!isAlive && neighbors == 3);
                pingPong.nextCellArray.arrayData[r][c] = willLive ? SlPingPongArray.ALIVE : SlPingPongArray.DEAD;
            }
        }
        pingPong.swapLiveAndNext();
    }

    /** Return {rows, cols}. */
    public int[] getNumRowsCols() {
        return new int[] { pingPong.NUM_ROWS, pingPong.NUM_COLS };
    }

    // Convenience accessors for renderers/clients
    public int[][] getLiveArray() {
        return pingPong.getLiveCellArray();
    }

    public void setCellAlive(int row, int col) {
        pingPong.setCellAlive(row, col);
    }

    public void setCellDead(int row, int col) {
        pingPong.setCellDead(row, col);
    }

    public void randomizeExisting() {
        pingPong.randomizeExisting();
    }

    public void loadFile(String fileName) {
        // Read file dimensions first
        int[] dims = readFileDimensions(fileName);
        if (dims != null) {
            int fileRows = dims[0];
            int fileCols = dims[1];

            // Reallocate if dimensions don't match (generic PPA behavior)
            if (pingPong == null || pingPong.NUM_ROWS != fileRows || pingPong.NUM_COLS != fileCols) {
                pingPong = new SlPingPongArray(fileRows, fileCols);
            }
        }

        // Now load the file data
        pingPong.loadFile(fileName);
    }
}
