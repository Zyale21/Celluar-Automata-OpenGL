//Zyale Brown-Sanger
//FALL 2025
//LAB_5
//SECTION 10
package pkgSlUtils;

import org.lwjgl.glfw.*;

import java.util.Objects;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.system.MemoryUtil.*;
import static pkgDriver.SlSpot.WINDOW_TITLE;

public class SlWindowManager {
    private long glfwWindowHandle;
    private int windowWidth;
    private int windowHeight;
    private final String windowTitle;

    private GLFWErrorCallback errorCallback;
    private GLFWKeyCallback keyCallback;
    private GLFWFramebufferSizeCallback fbCallback;

    public SlWindowManager(int width, int height, String title) {
        this.windowWidth = width;
        this.windowHeight = height;
        this.windowTitle = title;
    }

    // Convenience factory to match Driver usage: SlWindowManager.get(w, h)
    public static SlWindowManager get(int width, int height) {
        return new SlWindowManager(width, height, WINDOW_TITLE);
    }

    public void initialize() {
        glfwSetErrorCallback(errorCallback = GLFWErrorCallback.createPrint(System.err));

        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
        glfwWindowHint(GLFW_SAMPLES, 4); // MSAA

        glfwWindowHandle = glfwCreateWindow(windowWidth, windowHeight, windowTitle, NULL, NULL);

        if (glfwWindowHandle == NULL) {
            throw new RuntimeException("Failed to create the GLFW window");
        }

        setupCallbacks();

        glfwGetVideoMode(glfwGetPrimaryMonitor());
        glfwSetWindowPos(glfwWindowHandle, 100, 100);
        glfwMakeContextCurrent(glfwWindowHandle);
        glfwSwapInterval(1); // VSync
        glfwShowWindow(glfwWindowHandle);
    }

    private void setupCallbacks() {
        glfwSetKeyCallback(glfwWindowHandle, keyCallback = new GLFWKeyCallback() {
            public void invoke(long window, int key, int scancode, int action, int mods) {
                if (key == GLFW_KEY_ESCAPE && action == GLFW_RELEASE) {
                    glfwSetWindowShouldClose(window, true);
                }
            }
        });

        glfwSetFramebufferSizeCallback(glfwWindowHandle, fbCallback = new GLFWFramebufferSizeCallback() {
            public void invoke(long window, int w, int h) {
                if (w > 0 && h > 0) {
                    windowWidth = w;
                    windowHeight = h;
                }
            }
        });
    }

    public boolean shouldClose() {
        return glfwWindowShouldClose(glfwWindowHandle);
    }

    public void pollEvents() {
        glfwPollEvents();
    }

    public void swapBuffers() {
        glfwSwapBuffers(glfwWindowHandle);
    }

    public void getFramebufferSize(int[] width, int[] height) {
        glfwGetFramebufferSize(glfwWindowHandle, width, height);
    }

    public void destroyGlfwWindow() {
        glfwDestroyWindow(glfwWindowHandle);
        keyCallback.free();
        fbCallback.free();
    }

    public void terminate() {
        glfwTerminate();
        if (errorCallback != null) {
            Objects.requireNonNull(glfwSetErrorCallback(null)).free();
        }
    }

    public int getWindowWidth() {
        return windowWidth;
    }

    public int getWindowHeight() {
        return windowHeight;
    }
}