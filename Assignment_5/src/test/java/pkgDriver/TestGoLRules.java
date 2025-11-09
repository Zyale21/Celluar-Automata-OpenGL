package pkgDriver;

import pkgSlUtils.SlGoLArray;
import java.util.Arrays;

/**
 * Diagnostic tool to verify Game of Life rules are correct
 */
public class TestGoLRules {
    
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║     GAME OF LIFE RULES DIAGNOSTIC TOOL           ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        System.out.println();
        
        // Test 1: Simple beehive should be stable
        System.out.println("TEST 1: Beehive (should be stable)");
        System.out.println("═".repeat(50));
        testBeehive();
        System.out.println();
        
        // Test 2: Blinker should oscillate with period 2
        System.out.println("TEST 2: Blinker (should oscillate with period 2)");
        System.out.println("═".repeat(50));
        testBlinker();
        System.out.println();
        
        // Test 3: Block should be stable
        System.out.println("TEST 3: Block (should be stable)");
        System.out.println("═".repeat(50));
        testBlock();
        System.out.println();
        
        // Test 4: Load and analyze your actual file
        if (args.length > 0) {
            System.out.println("TEST 4: Analyzing your file");
            System.out.println("═".repeat(50));
            analyzeFile(args[0]);
        }
    }
    
    private static void testBeehive() {
        SlGoLArray gol = new SlGoLArray(8, 8);
        
        // Create beehive pattern
        //   ■ ■
        //  ■   ■
        //   ■ ■
        gol.setCellAlive(2, 3);
        gol.setCellAlive(2, 4);
        gol.setCellAlive(3, 2);
        gol.setCellAlive(3, 5);
        gol.setCellAlive(4, 3);
        gol.setCellAlive(4, 4);
        
        System.out.println("Generation 0:");
        printGrid(gol.getLiveArray());
        int gen0Count = countAlive(gol.getLiveArray());
        System.out.println("Alive: " + gen0Count);
        
        // Advance one generation
        gol.onTickUpdate();
        
        System.out.println("\nGeneration 1:");
        printGrid(gol.getLiveArray());
        int gen1Count = countAlive(gol.getLiveArray());
        System.out.println("Alive: " + gen1Count);
        
        if (gen0Count == gen1Count && gen0Count == 6) {
            System.out.println("✓ PASS: Beehive is stable (6 cells)");
        } else {
            System.out.println("✗ FAIL: Beehive changed! Expected 6 alive both gens");
            System.out.println("  Gen 0: " + gen0Count + ", Gen 1: " + gen1Count);
        }
    }
    
    private static void testBlinker() {
        SlGoLArray gol = new SlGoLArray(5, 5);
        
        // Create horizontal blinker: ■ ■ ■
        gol.setCellAlive(2, 1);
        gol.setCellAlive(2, 2);
        gol.setCellAlive(2, 3);
        
        System.out.println("Generation 0 (horizontal):");
        printGrid(gol.getLiveArray());
        int gen0Count = countAlive(gol.getLiveArray());
        
        gol.onTickUpdate();
        
        System.out.println("\nGeneration 1 (should be vertical):");
        printGrid(gol.getLiveArray());
        int gen1Count = countAlive(gol.getLiveArray());
        
        // Check if it's vertical (col 2, rows 1,2,3)
        int[][] arr = gol.getLiveArray();
        boolean isVertical = (arr[1][2] == 1 && arr[2][2] == 1 && arr[3][2] == 1);
        
        gol.onTickUpdate();
        
        System.out.println("\nGeneration 2 (should be horizontal again):");
        printGrid(gol.getLiveArray());
        int gen2Count = countAlive(gol.getLiveArray());
        
        if (gen0Count == 3 && gen1Count == 3 && gen2Count == 3 && isVertical) {
            System.out.println("✓ PASS: Blinker oscillates correctly");
        } else {
            System.out.println("✗ FAIL: Blinker not working correctly");
            System.out.println("  Counts: " + gen0Count + " → " + gen1Count + " → " + gen2Count);
            System.out.println("  Is vertical: " + isVertical);
        }
    }
    
    private static void testBlock() {
        SlGoLArray gol = new SlGoLArray(6, 6);
        
        // Create 2x2 block
        gol.setCellAlive(2, 2);
        gol.setCellAlive(2, 3);
        gol.setCellAlive(3, 2);
        gol.setCellAlive(3, 3);
        
        System.out.println("Generation 0:");
        printGrid(gol.getLiveArray());
        int gen0Count = countAlive(gol.getLiveArray());
        
        gol.onTickUpdate();
        
        System.out.println("\nGeneration 1:");
        printGrid(gol.getLiveArray());
        int gen1Count = countAlive(gol.getLiveArray());
        
        if (gen0Count == 4 && gen1Count == 4) {
            System.out.println("✓ PASS: Block is stable (4 cells)");
        } else {
            System.out.println("✗ FAIL: Block changed!");
            System.out.println("  Gen 0: " + gen0Count + ", Gen 1: " + gen1Count);
        }
    }
    
    private static void analyzeFile(String filename) {
        try {
            System.out.println("Loading file: " + filename);
            
            int[] dims = SlGoLArray.readFileDimensions(filename);
            if (dims == null) {
                System.out.println("✗ Could not read dimensions from file");
                return;
            }
            
            SlGoLArray gol = new SlGoLArray(dims[0], dims[1]);
            gol.loadFile(filename);
            
            System.out.println("Grid: " + dims[0] + "x" + dims[1]);
            
            // Track pattern for detecting oscillation/stability
            int[] history = new int[100];
            int[][] state0 = cloneArray(gol.getLiveArray());
            
            history[0] = countAlive(gol.getLiveArray());
            System.out.println("Generation 0: " + history[0] + " alive cells");
            
            // Run for 100 generations
            for (int gen = 1; gen < 100; gen++) {
                gol.onTickUpdate();
                history[gen] = countAlive(gol.getLiveArray());
                
                if (gen % 10 == 0 || gen < 10) {
                    System.out.println("Generation " + gen + ": " + history[gen] + " alive cells");
                }
                
                // Check if stable (still life)
                if (gen > 0 && history[gen] == history[gen-1]) {
                    if (arraysEqual(state0, gol.getLiveArray())) {
                        System.out.println("\n✓ Pattern STABILIZED at generation " + gen);
                        System.out.println("  Final count: " + history[gen] + " cells (STILL LIFE)");
                        return;
                    }
                }
                
                // Check for period-2 oscillator
                if (gen >= 2 && history[gen] == history[gen-2]) {
                    System.out.println("\n⚠ Pattern appears to be a PERIOD-2 OSCILLATOR");
                    System.out.println("  Oscillating between " + history[gen-1] + " and " + history[gen] + " cells");
                    return;
                }
                
                // Save state every few gens for period detection
                if (gen == 50) {
                    state0 = cloneArray(gol.getLiveArray());
                }
            }
            
            System.out.println("\n⚠ Pattern did not stabilize within 100 generations");
            System.out.println("  Final count: " + history[99] + " cells");
            
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void printGrid(int[][] grid) {
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                System.out.print(grid[r][c] == 1 ? "■ " : "· ");
            }
            System.out.println();
        }
    }
    
    private static int countAlive(int[][] grid) {
        int count = 0;
        for (int[] row : grid) {
            for (int cell : row) {
                if (cell == 1) count++;
            }
        }
        return count;
    }
    
    private static int[][] cloneArray(int[][] src) {
        int[][] dest = new int[src.length][];
        for (int i = 0; i < src.length; i++) {
            dest[i] = Arrays.copyOf(src[i], src[i].length);
        }
        return dest;
    }
    
    private static boolean arraysEqual(int[][] a, int[][] b) {
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) {
            if (!Arrays.equals(a[i], b[i])) return false;
        }
        return true;
    }
}
