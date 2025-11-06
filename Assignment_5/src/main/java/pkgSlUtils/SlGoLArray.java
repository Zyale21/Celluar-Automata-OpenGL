// Conway's Game of Life state container built on top of SlPingPongArray
package pkgSlUtils;

public class SlGoLArray {
    private final SlPingPongArray pingPong;

    public SlGoLArray(int rows, int cols) {
        this.pingPong = new SlPingPongArray(rows, cols);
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
        pingPong.loadFile(fileName);
    }
}
