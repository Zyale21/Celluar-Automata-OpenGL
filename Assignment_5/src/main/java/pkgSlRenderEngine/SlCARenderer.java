//Zyale Brown-Sanger
//FALL 2025
//LAB_5
//SECTION 10
package pkgSlRenderEngine;

import org.joml.Vector4f;
import org.lwjgl.BufferUtils;
import pkgSlUtils.SlGoLArray;
import pkgSlUtils.SlWindowManager;

import java.io.File;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;
import static pkgDriver.SlSpot.*;
import static pkgSlRenderEngine.SlSpot.SLEEP_INTERVAL;

public class SlCARenderer extends SlRenderer {
    // Background color array (R, G, B, A) - PINK/MAGENTA background
    private static final float[] BG_COLOR = { 1.0f, 0.0f, 1.0f, 1.0f };

    // Cell color - dark squares for ALIVE cells only
    private static final Vector4f ALIVE_CELL_COLOR = new Vector4f(0.0f, 0.3f, 0.0f, 1.0f); // Dark green

    // Game of Life grid state manager
    private SlGoLArray lifeGrid;

    // Window manager reference
    private final SlWindowManager windowManager;

    // File to load
    private final String initialStateFile;
    private Path cachedProjectRoot;

    /**
     * Constructor for Cellular Automation Renderer
     */
    public SlCARenderer(SlWindowManager wm, SlCamera camera, String fileName) {
        super(wm, camera);
        this.windowManager = wm;
        this.initialStateFile = fileName;
        this.VPT = 4; // 4 vertices per tile (quad)
        this.IPT = 6; // 6 indices per tile (2 triangles)
        this.FPV = 3; // 3 floats per vertex (x, y, z only - no color)
        this.COLOR_FACTOR = new Vector4f(ALIVE_CELL_COLOR);
    }

    /**
     * Initialize rendering setup
     */
    @Override
    public void initRendering(int rows, int cols) {
        // Read dimensions from file first if file is provided
        String resolvedInputFile = resolveInputFile(initialStateFile);
        if (resolvedInputFile != null) {
            System.out.println("Attempting to load file: " + resolvedInputFile);
            System.out.println("Working directory: " + System.getProperty("user.dir"));

            int[] fileDims = SlGoLArray.readFileDimensions(resolvedInputFile);
            if (fileDims != null) {
                rows = fileDims[0];
                cols = fileDims[1];
                System.out.println("Loaded dimensions from file: " + rows + "x" + cols);
            } else {
                System.err.println("WARNING: Could not read dimensions from file: " + resolvedInputFile);
                System.err.println("Using default dimensions: " + rows + "x" + cols);
            }
        } else if (initialStateFile != null && !initialStateFile.isEmpty()) {
            System.err.println("WARNING: Could not locate file: " + initialStateFile);
            System.err.println("Working directory: " + System.getProperty("user.dir"));
            System.err.println("Using default dimensions: " + rows + "x" + cols);
        }

        // Set dimensions
        setRowsCols(rows, cols);

        // Calculate optimal tile size to fit window dynamically
        int windowWidth = windowManager.getWindowWidth();
        int windowHeight = windowManager.getWindowHeight();
        int calculatedTileSize = calculateOptimalTileSize(rows, cols, windowWidth, windowHeight);

        System.out.println("Window: " + windowWidth + "x" + windowHeight);
        System.out.println("Grid: " + rows + "x" + cols);
        System.out.println("Calculated tile size: " + calculatedTileSize + " pixels");

        int tileSizeToUse = TILE_LENGTH;
        if (tileSizeToUse <= 0) {
            tileSizeToUse = calculatedTileSize;
        }
        setTileWidthHeight(tileSizeToUse, tileSizeToUse);
        System.out.println("Tile size in use: " + tileSizeToUse + " pixels");

        System.out.println("Initializing GoL board: " + rows + " rows x " + cols + " cols");

        // Create Game of Life board with correct dimensions
        lifeGrid = new SlGoLArray(rows, cols);

        // Initialize with all dead cells first (ensure array is not null)
        int[][] cellStateMatrix = lifeGrid.getLiveArray();
        if (cellStateMatrix != null) {
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    cellStateMatrix[r][c] = 0; // Explicitly set to dead
                }
            }
        }

        // Load initial state from file
        boolean fileLoaded = false;
        if (resolvedInputFile != null) {
            System.out.println("Loading file: " + resolvedInputFile);

            try {
                lifeGrid.loadFile(resolvedInputFile);

                // Verify the board loaded correctly
                cellStateMatrix = lifeGrid.getLiveArray();
                if (cellStateMatrix != null) {
                    // Count alive cells
                    int aliveCount = 0;
                    for (int r = 0; r < rows; r++) {
                        for (int c = 0; c < cols; c++) {
                            if (cellStateMatrix[r][c] == 1) {
                                aliveCount++;
                            }
                        }
                    }

                    if (aliveCount > 0) {
                        System.out.println("✓ File loaded successfully!");
                        System.out.println("  Alive cells: " + aliveCount + " out of " + (rows * cols));
                        fileLoaded = true;

                        // Print initial state for debugging (first few rows)
                        System.out.println("\n  First 5 rows of loaded state:");
                        for (int r = 0; r < Math.min(rows, 5); r++) {
                            System.out.print("  Row " + r + ": ");
                            for (int c = 0; c < Math.min(cols, 16); c++) {
                                System.out.print(cellStateMatrix[r][c] == 1 ? "█" : "·");
                            }
                            System.out.println();
                        }
                    } else {
                        System.err.println("✗ WARNING: File loaded but all cells are dead (0 alive cells)");
                        System.err.println("  This might indicate a file parsing issue.");
                    }
                } else {
                    System.err.println("✗ ERROR: File loaded but array is null.");
                }
            } catch (Exception e) {
                System.err.println("✗ ERROR loading file: " + e.getMessage());
                e.printStackTrace();
            }
        }

        // If file didn't load or all cells are dead, create a test pattern
        if (!fileLoaded) {
            System.out.println("\n⚠ File not loaded. Creating test pattern instead...");
            cellStateMatrix = lifeGrid.getLiveArray();

            if (cellStateMatrix != null) {
                // Create a simple glider pattern for testing
                int midRow = rows / 2;
                int midCol = cols / 2;

                // Glider pattern
                lifeGrid.setCellAlive(midRow, midCol + 1);
                lifeGrid.setCellAlive(midRow + 1, midCol + 2);
                lifeGrid.setCellAlive(midRow + 2, midCol);
                lifeGrid.setCellAlive(midRow + 2, midCol + 1);
                lifeGrid.setCellAlive(midRow + 2, midCol + 2);

                // Add some blocks
                lifeGrid.setCellAlive(2, 2);
                lifeGrid.setCellAlive(2, 3);
                lifeGrid.setCellAlive(3, 2);
                lifeGrid.setCellAlive(3, 3);

                lifeGrid.setCellAlive(rows - 3, cols - 3);
                lifeGrid.setCellAlive(rows - 3, cols - 2);
                lifeGrid.setCellAlive(rows - 2, cols - 3);
                lifeGrid.setCellAlive(rows - 2, cols - 2);

                int aliveCount = 13; // We just added 13 cells
                System.out.println("✓ Created test pattern with " + aliveCount + " alive cells");
                System.out.println("  (Includes glider + 2 blocks)");
            } else {
                System.err.println("✗ CRITICAL ERROR: Cannot initialize board - array is null!");
                System.err.println("  Check SlGoLArray and SlPingPongArray initialization");
            }
        }

        // Create shader using the actual shader files (vs_0.glsl, fs_0.glsl)
        createShaderObject("vs_0.glsl", "fs_0.glsl", 0);
        setCurrentShaderOpIndex(0, true);

        // Generate vertex and index arrays
        generateVertexArray();
        int totalIndices = tileRows * tileCols * IPT;
        vertexIndicesArray = new int[totalIndices];

        System.out.println("Total vertices: " + (tileRows * tileCols * VPT));
        System.out.println("Total indices: " + totalIndices);

        // Fill index array (same for all tiles)
        int idxPos = 0;
        for (int row = 0; row < tileRows; row++) {
            for (int col = 0; col < tileCols; col++) {
                int baseVertex = (row * tileCols + col) * VPT;
                fillIndicesArray(row, col, idxPos, baseVertex);
                idxPos += IPT;
            }
        }

        // Create VAO, VBO, EBO
        setupBuffers();

        // Generate initial vertex data
        generateLCVertexArray();

        System.out.println("Rendering initialization complete!");
    }

    /**
     * Setup OpenGL buffers (VAO, VBO, EBO) - position-only vertices
     */
    private void setupBuffers() {
        // Generate VAO
        vaoID = glGenVertexArrays();
        glBindVertexArray(vaoID);

        // Generate VBO
        vboID = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vboID);
        glBufferData(GL_ARRAY_BUFFER, (long) vertexFloatsArray.length * Float.BYTES, GL_DYNAMIC_DRAW);

        // Position attribute only (location = 0), 3 floats per vertex
        glVertexAttribPointer(0, 3, GL_FLOAT, false, FPV * Float.BYTES, 0);
        glEnableVertexAttribArray(0);

        // Generate EBO
        eboID = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, eboID);
        IntBuffer indexBuffer = BufferUtils.createIntBuffer(vertexIndicesArray.length);
        indexBuffer.put(vertexIndicesArray);
        indexBuffer.flip();
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, indexBuffer, GL_STATIC_DRAW);

        // Unbind
        glBindVertexArray(0);
    }

    /**
     * Generate vertex array based on Game of Life state (position only)
     */
    private void generateLCVertexArray() {
        int[][] cellStateMatrix = lifeGrid.getLiveArray();

        // Safety check
        if (cellStateMatrix == null) {
            System.err.println("WARNING: cellStateMatrix is null in generateLCVertexArray");
            return;
        }

        int vertexIdx = 0;

        int windowHeight = windowManager.getWindowHeight();
        float tileWidthF = tileWidth;
        float tileHeightF = tileHeight;
        if (tileWidthF <= 0 || tileHeightF <= 0) {
            float fallback = TILE_LENGTH;
            if (fallback <= 0) {
                fallback = 1.0f;
            }
            tileWidthF = fallback;
            tileHeightF = fallback;
        }

        // Ensure square tiles by matching width and height
        float tileSize = Math.min(tileWidthF, tileHeightF);
        tileWidthF = tileSize;
        tileHeightF = tileSize;

        float tilePadding = TILE_PADDING;
        float tileOffset = TILE_OFFSET;

        for (int row = 0; row < tileRows; row++) {
            for (int col = 0; col < tileCols; col++) {
                // Calculate tile position with padding and offset
                float x = tileOffset + col * (tileWidthF + tilePadding);
                float y = windowHeight - tileOffset - tileHeightF - row * (tileHeightF + tilePadding);

                // Bottom-left vertex (x, y, z only)
                vertexFloatsArray[vertexIdx++] = x;
                vertexFloatsArray[vertexIdx++] = y;
                vertexFloatsArray[vertexIdx++] = 0.0f;

                // Bottom-right vertex
                vertexFloatsArray[vertexIdx++] = x + tileWidthF;
                vertexFloatsArray[vertexIdx++] = y;
                vertexFloatsArray[vertexIdx++] = 0.0f;

                // Top-right vertex
                vertexFloatsArray[vertexIdx++] = x + tileWidthF;
                vertexFloatsArray[vertexIdx++] = y + tileHeightF;
                vertexFloatsArray[vertexIdx++] = 0.0f;

                // Top-left vertex
                vertexFloatsArray[vertexIdx++] = x;
                vertexFloatsArray[vertexIdx++] = y + tileHeightF;
                vertexFloatsArray[vertexIdx++] = 0.0f;
            }
        }

        // Update VBO with new vertex data
        glBindBuffer(GL_ARRAY_BUFFER, vboID);
        FloatBuffer vertexBuffer = BufferUtils.createFloatBuffer(vertexFloatsArray.length);
        vertexBuffer.put(vertexFloatsArray);
        vertexBuffer.flip();
        glBufferSubData(GL_ARRAY_BUFFER, 0, vertexBuffer);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
    }

    /**
     * Main rendering loop - proper Game of Life visualization
     */
    @Override
    public void renderScene() {
        // Set clear color to GREEN
        glClearColor(BG_COLOR[0], BG_COLOR[1], BG_COLOR[2], BG_COLOR[3]);
        loadUniformVariables();

        int frameCount = 0;
        int lastAliveCount = -1;

        // Main render loop
        while (!windowManager.shouldClose()) {
            windowManager.pollEvents();

            // Clear buffers
            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

            // Get current Game of Life state
            int[][] cellStateMatrix = lifeGrid.getLiveArray();

            // Safety check
            if (cellStateMatrix == null) {
                System.err.println("ERROR: cellStateMatrix is null!");
                break;
            }

            // Count alive cells and debug every 60 frames
            if (frameCount % 60 == 0) {
                int aliveCount = 0;
                for (int r = 0; r < tileRows; r++) {
                    for (int c = 0; c < tileCols; c++) {
                        if (cellStateMatrix[r][c] == 1) {
                            aliveCount++;
                        }
                    }
                }

                if (frameCount == 0) {
                    System.out.println("=== FIRST FRAME DEBUG ===");
                    System.out.println("Grid size: " + tileRows + "x" + tileCols);
                    System.out.println("Total cells: " + (tileRows * tileCols));
                    System.out.println("Alive cells: " + aliveCount);
                    System.out.println("Dead cells: " + ((tileRows * tileCols) - aliveCount));

                    // Print first few rows
                    System.out.println("\nFirst 5 rows of current state:");
                    for (int r = 0; r < Math.min(5, tileRows); r++) {
                        System.out.print("Row " + r + ": ");
                        for (int c = 0; c < Math.min(10, tileCols); c++) {
                            System.out.print(cellStateMatrix[r][c] + " ");
                        }
                        System.out.println();
                    }
                    System.out.println("========================");
                } else {
                    // Print periodic updates
                    if (aliveCount != lastAliveCount) {
                        System.out.println("Frame " + frameCount + " - Alive: " + aliveCount +
                                " (changed by " + (aliveCount - lastAliveCount) + ")");
                    }
                }
                lastAliveCount = aliveCount;
            }

            // Update vertex positions (only once per frame)
            generateLCVertexArray();

            // Bind VAO once for all rendering
            glBindVertexArray(vaoID);

            // Render each cell individually with its own color
            int renderedAliveCellCount = 0;

            for (int row = 0; row < tileRows; row++) {
                for (int col = 0; col < tileCols; col++) {
                    // Determine cell state (check if alive)
                    boolean isAlive = (cellStateMatrix[row][col] == 1);

                    // ONLY render alive cells (dead cells show background)
                    if (isAlive) {
                        // Dark green/black for alive cells
                        COLOR_FACTOR.set(0.0f, 0.3f, 0.0f, 1.0f);
                        renderedAliveCellCount++;

                        // Load the color uniform for this cell
                        if (shaderObjects[currentShaderIndex] != null) {
                            shaderObjects[currentShaderIndex].loadVector4f("COLOR_FACTOR", COLOR_FACTOR);
                        }

                        // Calculate index offset for this cell
                        int cellIndex = row * tileCols + col;
                        int indexOffset = cellIndex * IPT;

                        // Draw this alive cell (6 indices = 2 triangles)
                        glDrawElements(GL_TRIANGLES, IPT, GL_UNSIGNED_INT, (long) indexOffset * Integer.BYTES);
                    }
                    // Dead cells are NOT rendered - pink background shows through
                }
            }

            // Debug rendering on first frame
            if (frameCount == 0) {
                System.out.println(
                        "Rendering: " + renderedAliveCellCount + " alive cells (dark squares on pink background)");
            }

            // Unbind VAO
            glBindVertexArray(0);

            // Swap buffers
            windowManager.swapBuffers();

            // Update Game of Life to next generation
            lifeGrid.onTickUpdate();

            frameCount++;

            // Sleep if configured
            int frameSleepInterval = getFrameSleepInterval();
            if (frameSleepInterval > 0) {
                try {
                    Thread.sleep(frameSleepInterval);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        System.out.println("Total frames rendered: " + frameCount);
    }

    private int getFrameSleepInterval() {
        return SLEEP_INTERVAL;
    }

    /**
     * Attempt to resolve the requested input file against a few known locations.
     * Returns an absolute path if the file is found, or null otherwise.
     */
    private String resolveInputFile(String requestedPath) {
        if (requestedPath == null || requestedPath.isEmpty()) {
            return null;
        }

        File requestAsProvided = new File(requestedPath);
        if (requestAsProvided.isFile()) {
            return requestAsProvided.getAbsolutePath();
        }

        // Check relative to the current working directory
        File cwdCandidate = new File(System.getProperty("user.dir"), requestedPath);
        if (cwdCandidate.isFile()) {
            return cwdCandidate.getAbsolutePath();
        }

        Path projectRoot = locateProjectRoot();
        if (projectRoot != null) {
            Path directRootPath = projectRoot.resolve(requestedPath);
            if (Files.isRegularFile(directRootPath)) {
                return directRootPath.toAbsolutePath().toString();
            }

            String baseName = new File(requestedPath).getName();
            Path baseNamePath = projectRoot.resolve(baseName);
            if (Files.isRegularFile(baseNamePath)) {
                return baseNamePath.toAbsolutePath().toString();
            }
        }

        return null;
    }

    private Path locateProjectRoot() {
        if (cachedProjectRoot != null) {
            return cachedProjectRoot;
        }

        Path current = Paths.get(System.getProperty("user.dir")).toAbsolutePath();
        while (current != null) {
            if (Files.exists(current.resolve("build.gradle")) || Files.exists(current.resolve("settings.gradle"))
                    || Files.exists(current.resolve("gradlew"))) {
                cachedProjectRoot = current;
                break;
            }
            current = current.getParent();
        }
        return cachedProjectRoot;
    }

    /**
     * Calculate optimal tile size to fit the grid within the window
     * with some padding, ensuring tiles are visible but not too large
     */
    private int calculateOptimalTileSize(int rows, int cols, int windowWidth, int windowHeight) {
        int horizontalPadding = Math.max(0, TILE_OFFSET * 2);
        int verticalPadding = Math.max(0, TILE_OFFSET * 2);
        int availableWidth = Math.max(1, windowWidth - horizontalPadding);
        int availableHeight = Math.max(1, windowHeight - verticalPadding);

        // Calculate maximum tile size for each dimension
        int tileSizeForWidth = availableWidth / cols;
        int tileSizeForHeight = availableHeight / rows;

        // Use the smaller of the two to ensure everything fits
        int tileSize = Math.min(tileSizeForWidth, tileSizeForHeight);

        // Enforce reasonable bounds
        tileSize = Math.max(tileSize, 5); // Minimum 5 pixels (still visible)
        tileSize = Math.min(tileSize, 200); // Maximum 200 pixels (not too huge)

        return tileSize;
    }
}