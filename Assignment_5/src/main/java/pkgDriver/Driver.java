//Zyale Brown-Sanger
//FALL 2025
//LAB_5
//SECTION 10
package pkgDriver;

import org.joml.Vector3f;
import pkgSlRenderEngine.SlCamera;
import pkgSlUtils.SlWindowManager;
import pkgSlRenderEngine.SlRenderer;
import pkgSlRenderEngine.SlCARenderer;

import static pkgDriver.SlSpot.*;

public class Driver {
    public static void main(String[] args) {
        SlWindowManager windowManager = SlWindowManager.get(WIN_WIDTH, WIN_HEIGHT);
        int defaultRows = 19;
        int defaultCols = 22;

        float[] cameraFrustum = { FRUSTUM_LEFT, FRUSTUM_RIGHT, FRUSTUM_BOTTOM, FRUSTUM_TOP, Z_NEAR, Z_FAR };
        final Vector3f cameraLocation = new Vector3f(0, 0, 0.0f);
        SlCamera camera = new SlCamera(cameraFrustum, cameraLocation);
        SlRenderer gameRenderer = new SlCARenderer(windowManager, camera, args[0]);

        gameRenderer.initOpenGL();
        gameRenderer.initRendering(defaultRows, defaultCols);
        gameRenderer.renderScene();
        windowManager.destroyGlfwWindow();
        windowManager.terminate();
    } // public static void main(String[] args)
} // public class Driver
