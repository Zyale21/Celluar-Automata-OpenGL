//Zyale Brown-Sanger
//SECTION 10
//FALL 2025
//LAB_3
package pkgSlUtils;

import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWFramebufferSizeCallback;
import org.lwjgl.glfw.GLFWKeyCallback;
import pkgDriver.SlSpot;

import java.util.Objects;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.system.MemoryUtil.NULL;

public class SlWindowManager {
    private long window;
    private int windowWidth;
    private int windowHeight;
    private final SlSpot spotConfig;

    private GLFWErrorCallback errorCallback;
    private GLFWKeyCallback keyCallback;
    private GLFWFramebufferSizeCallback fbCallback;

    public SlWindowManager(SlSpot config) {
        this.spotConfig = config;
        this.windowWidth = config.getInitialWidth();
        this.windowHeight = config.getInitialHeight();
    }

    public void initialize() {
        glfwSetErrorCallback(errorCallback = GLFWErrorCallback.createPrint(System.err));

        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
        glfwWindowHint(GLFW_SAMPLES, spotConfig.getSamples());

        window = glfwCreateWindow(windowWidth, windowHeight, spotConfig.getWindowTitle(), NULL, NULL);

        if (window == NULL) {
            throw new RuntimeException("Failed to create the GLFW window");
        }

        setupCallbacks();

        glfwGetVideoMode(glfwGetPrimaryMonitor());
        glfwSetWindowPos(window, spotConfig.getWinPosX(), spotConfig.getWinPosY());
        glfwMakeContextCurrent(window);
        glfwSwapInterval(spotConfig.getVsyncInterval());
        glfwShowWindow(window);
    } //intialize

    private void setupCallbacks() {
        glfwSetKeyCallback(window, keyCallback = new GLFWKeyCallback() {
            public void invoke(long window, int key, int scancode, int action, int mods) {
                if (key == GLFW_KEY_ESCAPE && action == GLFW_RELEASE) {
                    glfwSetWindowShouldClose(window, true);
                }
            }
        });

        glfwSetFramebufferSizeCallback(window, fbCallback = new GLFWFramebufferSizeCallback() {
            public void invoke(long window, int w, int h) {
                if (w > 0 && h > 0) {
                    windowWidth = w;
                    windowHeight = h;
                }
            }
        });
    } //setupCallbacks

    public boolean shouldClose() {
        return glfwWindowShouldClose(window);
    } //shouldClose()

    public void pollEvents() {
        glfwPollEvents();
    } //pollEvents()

    public void swapBuffers() {
        glfwSwapBuffers(window);
    } //swapBuffers()

    public void getFramebufferSize(int[] width, int[] height) {
        glfwGetFramebufferSize(window, width, height);
    } //getFrameBufferSize()

    public void destroy() {
        glfwDestroyWindow(window);
        keyCallback.free();
        fbCallback.free();
    } //destroy()

    public void terminate() {
        glfwTerminate();
        if (errorCallback != null) {
            Objects.requireNonNull(glfwSetErrorCallback(null)).free();
        }
    } //terminate()


    public int getWindowWidth() {
        return windowWidth;
    } //getWindowWidth()

    public int getWindowHeight() {
        return windowHeight;
    }//getWindowHeight()

} //SlWindowManager class