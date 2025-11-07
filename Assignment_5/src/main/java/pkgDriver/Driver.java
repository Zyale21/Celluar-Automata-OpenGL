package pkgDriver;

import org.joml.Vector3f;
import pkgSlRenderEngine.SlCamera;
import pkgSlUtils.SlWindowManager;
import pkgSlRenderEngine.SlRenderer;
import pkgSlRenderEngine.SlCARenderer;

import static pkgDriver.SlSpot.*;

public class Driver {
    public static void main(String[] args) {
        SlWindowManager my_win = SlWindowManager.get(WIN_WIDTH, WIN_HEIGHT);
        int NUM_ROWS = 19, NUM_COLS = 22;

        float[] camParams = { FRUSTUM_LEFT, FRUSTUM_RIGHT, FRUSTUM_BOTTOM, FRUSTUM_TOP, Z_NEAR, Z_FAR };
        final Vector3f myCameraLocation = new Vector3f(0, 0, 0.0f);
        SlCamera myCamera = new SlCamera(camParams, myCameraLocation);
        String inputFile = (args.length > 0) ? args[0] : "";
        SlRenderer currentScene = new SlCARenderer(my_win, myCamera, inputFile);

        currentScene.initOpenGL();
        currentScene.initRendering(NUM_ROWS, NUM_COLS);
        currentScene.renderScene();
        my_win.destroyGlfwWindow();
    } // public static void main(String[] args)
} // public class Driver
