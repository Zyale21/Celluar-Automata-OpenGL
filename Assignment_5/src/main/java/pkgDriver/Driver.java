package pkgDriver;

import org.joml.Vector3f;
import pkgSlRenderEngine.SlCamera;
import pkgSlUtils.SlWindowManager;
import pkgSlRenderEngine.SlRenderer;
import pkgSlRenderEngine.SlCARenderer;

import static pkgDriver.SlSpot.*;

import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class Driver {
    private static String resolveInputFile(String arg) {
        System.out.println("Working directory: " + System.getProperty("user.dir"));

        // 1) Build candidate paths to try
        List<Path> tries = new ArrayList<>();

        // Raw arg as given
        if (arg != null && !arg.isBlank()) {
            tries.add(Paths.get(arg));
        }

        // Only the filename (strip leading dirs if user passed a path)
        String filename = (arg == null || arg.isBlank())
                ? "gol_input_1.txt"
                : Paths.get(arg).getFileName().toString();

        // Common locations relative to working dir
        tries.add(Paths.get(filename)); // ./gol_input_1.txt
        tries.add(Paths.get("assets", filename)); // ./assets/gol_input_1.txt
        tries.add(Paths.get("assets", "input", filename)); // ./assets/input/gol_input_1.txt

        // 2) Return the first that exists
        for (Path p : tries) {
            try {
                if (Files.exists(p) && Files.isRegularFile(p)) {
                    System.out.println("Found input file: " + p.toAbsolutePath());
                    return p.toString();
                }
            } catch (Exception ignored) {
            }
        }

        // 3) Helpful diagnostics
        System.err.println("ERROR: Could not find the input file. Tried these locations:");
        for (Path p : tries) {
            System.err.println("  - " + p.toAbsolutePath());
        }

        // List contents of assets folders if they exist (helps spot typos)
        try {
            Path assetsDir = Paths.get("assets");
            if (Files.isDirectory(assetsDir)) {
                System.err.println("\nassets/ contains:");
                try (DirectoryStream<Path> ds = Files.newDirectoryStream(assetsDir)) {
                    for (Path entry : ds)
                        System.err.println("  - " + entry.getFileName());
                }
            }
            Path assetsInputDir = Paths.get("assets", "input");
            if (Files.isDirectory(assetsInputDir)) {
                System.err.println("\nassets/input/ contains:");
                try (DirectoryStream<Path> ds = Files.newDirectoryStream(assetsInputDir)) {
                    for (Path entry : ds)
                        System.err.println("  - " + entry.getFileName());
                }
            }
        } catch (Exception ignored) {
        }

        // Fail fast with a clear message
        throw new RuntimeException("Input file not found. See paths tried above.");
    }

    public static void main(String[] args) {
        // Determine the requested path from args (or default filename)
        String requested = (args.length > 0) ? args[0] : "gol_input_1.txt";

        // Resolve to an existing file among root, assets/, assets/input/
        String inputFile = resolveInputFile(requested);

        // --- Continue setup ---
        SlWindowManager my_win = SlWindowManager.get(WIN_WIDTH, WIN_HEIGHT);
        // Initial dimensions (will be overridden by file dimensions when file is
        // loaded)
        // The SlGoLArray will reallocate to match the input file dimensions
        int NUM_ROWS = 19, NUM_COLS = 22;

        float[] camParams = { FRUSTUM_LEFT, FRUSTUM_RIGHT, FRUSTUM_BOTTOM, FRUSTUM_TOP, Z_NEAR, Z_FAR };
        final Vector3f myCameraLocation = new Vector3f(0, 0, 0.0f);
        SlCamera myCamera = new SlCamera(camParams, myCameraLocation);

        // Use fixed shader names vs_0 / fs_0; the input file is only for GOL data
        SlRenderer currentScene = new SlCARenderer(my_win, myCamera, inputFile);

        currentScene.initOpenGL();
        currentScene.initRendering(NUM_ROWS, NUM_COLS);
        currentScene.renderScene();
        my_win.destroyGlfwWindow();
    } // public static void main(String[] args)
} // public class Driver
