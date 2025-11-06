//Zyale Brown-Sanger
//SECTION 10
//FALL 2025
//LAB_3
package pkgDriver;

import pkgSlRenderEngine.SlCARender;
import pkgSlUtils.SlWindowManager;

import static pkgDriver.SlSpot.*;

public class Driver {
    public static void main(String[] myArgs) {
        new Driver().run();
    }

    private void run() {
        SlWindowManager windowManager = null;
        try {
            windowManager = new SlWindowManager(WIN_WIDTH, WIN_HEIGHT, WINDOW_TITLE);
            windowManager.initialize();

            // Keep Driver slim: delegate all GL work to the renderer
            SlCARender renderer = new SlCARender(windowManager, 11, 7);
            renderer.renderScene();

            windowManager.destroy();
        } finally {
            if (windowManager != null) {
                windowManager.terminate();
            }
        }
    }
}