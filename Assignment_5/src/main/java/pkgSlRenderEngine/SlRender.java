// Base renderer that owns the GL context setup and the main render loop
package pkgSlRenderEngine;

import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL;
import pkgSlUtils.SlWindowManager;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL20.*;

public abstract class SlRender {
    protected final SlWindowManager windowManager;
    protected final Matrix4f viewProjMatrix = new Matrix4f();
    protected FloatBuffer matrixBuffer;
    protected int vpMatLocation;
    protected int renderColorLocation;
    protected int shaderProgramId;
    // Optional CA-style controls
    protected int tileRows;
    protected int tileCols;
    protected boolean updateVertexArray = false;
    protected int sleepIntervalMs = 0;

    protected SlRender(SlWindowManager windowManager) {
        this.windowManager = windowManager;
    }

    public void renderScene() {
        initOpenGL();
        onInit();
        while (!windowManager.shouldClose()) {
            windowManager.pollEvents();

            int[] w = new int[1], h = new int[1];
            windowManager.getFramebufferSize(w, h);
            int fbWidth = Math.max(1, w[0]);
            int fbHeight = Math.max(1, h[0]);

            glViewport(0, 0, fbWidth, fbHeight);
            viewProjMatrix.identity();
            viewProjMatrix.ortho(0, fbWidth, fbHeight, 0, -1, 1);
            glUniformMatrix4fv(vpMatLocation, false, viewProjMatrix.get(matrixBuffer));

            glClear(GL_COLOR_BUFFER_BIT);

            // CA-style update flow; subclasses can override the hooks below
            if (updateVertexArray) {
                initRendering(tileRows, tileCols);
                flipVertexArray();
                flipIndexArray();
                updateVertexArray = false;
            }

            flipVertexArray();
            flipIndexArray();
            renderVertexBuffer(fbWidth, fbHeight);

            if (sleepIntervalMs != 0) {
                try {
                    Thread.sleep(sleepIntervalMs);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }

            windowManager.swapBuffers();
        }
    }

    protected void initOpenGL() {
        matrixBuffer = BufferUtils.createFloatBuffer(16);

        GL.createCapabilities();

        glDisable(GL_DEPTH_TEST);
        glDisable(GL_CULL_FACE);
        glClearColor(0.0f, 0.0f, 0.0f, 1.0f);

        shaderProgramId = glCreateProgram();

        int vs = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vs,
                "#version 120\n" +
                        "uniform mat4 viewProjMatrix;\n" +
                        "attribute vec2 position;\n" +
                        "void main() {\n" +
                        "  gl_Position = viewProjMatrix * vec4(position, 0.0, 1.0);\n" +
                        "}");
        glCompileShader(vs);
        glAttachShader(shaderProgramId, vs);

        int fs = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fs,
                "#version 120\n" +
                        "uniform vec3 color;\n" +
                        "void main() {\n" +
                        "  gl_FragColor = vec4(color, 1.0);\n" +
                        "}");
        glCompileShader(fs);
        glAttachShader(shaderProgramId, fs);

        glLinkProgram(shaderProgramId);
        glUseProgram(shaderProgramId);

        vpMatLocation = glGetUniformLocation(shaderProgramId, "viewProjMatrix");
        renderColorLocation = glGetUniformLocation(shaderProgramId, "color");
    }

    // Hook for subclasses to create buffers/resources
    protected abstract void onInit();

    // Hook for subclasses to draw per frame (fallback if they don't override renderVertexBuffer)
    protected void onFrame(int fbWidth, int fbHeight) { }

    // Hooks mirroring the screenshot flow; default to delegating to onFrame/no-ops
    protected void initRendering(int rows, int cols) { }
    protected void flipVertexArray() { }
    protected void flipIndexArray() { }
    protected void renderVertexBuffer(int fbWidth, int fbHeight) { onFrame(fbWidth, fbHeight); }

    public int getColorUniformLocation() {
        return renderColorLocation;
    }

    // Utility setters for subclasses/clients
    public void setRowsCols(int rows, int cols) { this.tileRows = rows; this.tileCols = cols; }
    public void setUpdateVertexArrayStatus(boolean value) { this.updateVertexArray = value; }
    public void setSleepIntervalMs(int ms) { this.sleepIntervalMs = ms; }
}
