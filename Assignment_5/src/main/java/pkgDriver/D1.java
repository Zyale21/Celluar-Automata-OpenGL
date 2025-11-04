//Zyale Brown-Sanger
//SECTION 10
//FALL 2025
//LAB_3
package pkgDriver;

import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;
import pkgSlUtils.SlWindowManager;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL20.*;

public class D1 {
    private final Matrix4f viewProjMatrix = new Matrix4f();
    private FloatBuffer matrixBuffer;
    private SlWindowManager windowManager;
    private SlSpot spotConfig;
    private int vpMatLocation;
    private int renderColorLocation;

    public static void main(String[] myArgs) {
        new D1().render();
    }

    private float[] getVertices(int fbWidth, int fbHeight) {
        float squareSize = spotConfig.getSquareSize();
        int rows = spotConfig.getGridRows();
        int cols = spotConfig.getGridCols();
        float padding = spotConfig.getGridPadding();
        float offset = spotConfig.getGridOffset();
        // Calculate aspect ratio and world dimensions
        float aspect = (float) fbWidth / (float) fbHeight;
        float halfWorldX = spotConfig.getHalfWorldY() * aspect;
        float halfWorldY = spotConfig.getHalfWorldY();

        float worldWidth = halfWorldX * 2;
        float worldHeight = halfWorldY * 2;

        // Create vertices for all squares
        int totalSquares = rows * cols;
        float[] vertices = new float[totalSquares * 8]; // 4 vertices * 2 coordinates per square

        int vertexIndex = 0;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                // Calculate position in window coordinates (pixel space)
                float X = offset + col * (squareSize + padding);
                float Y = offset + row * (squareSize + padding);

                // Convert window pixel coordinates to world coordinates
                // X: map [0, fbWidth] to [-halfWorldX, halfWorldX]
                // Y: map [0, fbHeight to [halfWorldY, -halfWorldY] (Y is inverted in window space)
                float xMin = -halfWorldX + (X / fbWidth) * worldWidth;
                float xMax = -halfWorldX + ((X + squareSize) / fbWidth) * worldWidth;
                float yMax = halfWorldY - (Y / fbHeight) * worldHeight;
                float yMin = halfWorldY - ((Y + squareSize) / fbHeight) * worldHeight;

                // Bottom-left
                vertices[vertexIndex++] = xMin;
                vertices[vertexIndex++] = yMin;

                // Bottom-right
                vertices[vertexIndex++] = xMax;
                vertices[vertexIndex++] = yMin;

                // Top-right
                vertices[vertexIndex++] = xMax;
                vertices[vertexIndex++] = yMax;

                // Top-left
                vertices[vertexIndex++] = xMin;
                vertices[vertexIndex++] = yMax;
            }
        }

        return vertices;
    } //getVertices()

    private void render() {
        try {
            spotConfig = new SlSpot();
            windowManager = new SlWindowManager(spotConfig);
            windowManager.initialize();
            renderLoop();
            windowManager.destroy();
        } finally {
            windowManager.terminate();
        }
    } //render()

    private void renderLoop() {
        initOpenGL();
        renderObjects();
    } //renderLoop

    private void initOpenGL() {
        matrixBuffer = BufferUtils.createFloatBuffer(spotConfig.getMatrixSize());

        GL.createCapabilities();
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
        glViewport(spotConfig.getViewportX(), spotConfig.getViewportY(),
                windowManager.getWindowWidth(), windowManager.getWindowHeight());
        glClearColor(spotConfig.getClearRed(), spotConfig.getClearGreen(),
                spotConfig.getClearBlue(), spotConfig.getClearAlpha());

        int shader_program = glCreateProgram();

        int vs = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vs,
                "uniform mat4 viewProjMatrix;" +
                        "void main(void) {" +
                        "  gl_Position = viewProjMatrix * gl_Vertex;" +
                        "}");
        glCompileShader(vs);
        glAttachShader(shader_program, vs);

        int fs = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fs,
                "uniform vec3 color;" +
                        "void main(void) {" +
                        "  gl_FragColor = vec4(color, 1.0);" +
                        "}");
        glCompileShader(fs);
        glAttachShader(shader_program, fs);

        glLinkProgram(shader_program);
        glUseProgram(shader_program);

        vpMatLocation = glGetUniformLocation(shader_program, spotConfig.getViewMatrixName());
        renderColorLocation = glGetUniformLocation(shader_program, spotConfig.getColorName());
    } //initOpenGL

    private void renderObjects() {
        int vbo = glGenBuffers();
        int ibo = glGenBuffers();
        int[] indices = spotConfig.getIndices();

        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ibo);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER,BufferUtils.
                createIntBuffer(indices.length).
                put(indices).flip(), GL_STATIC_DRAW);

        glEnableClientState(GL_VERTEX_ARRAY);
        glUniform3f(renderColorLocation, spotConfig.getColorR(),
                spotConfig.getColorG(), spotConfig.getColorB());
        glPolygonMode(GL_FRONT_AND_BACK, GL_FILL);

        while (!windowManager.shouldClose()) {
            windowManager.pollEvents();

            int[] w = new int[1], h = new int[1];
            windowManager.getFramebufferSize(w, h);
            int fbWidth = Math.max(1, w[0]);
            int fbHeight = Math.max(1, h[0]);

            // Recalculate vertices based on current framebuffer size
            float[] vertices = getVertices(fbWidth, fbHeight);

            glBindBuffer(GL_ARRAY_BUFFER, vbo);
            glBufferData(GL_ARRAY_BUFFER,BufferUtils.
                    createFloatBuffer(vertices.length).
                    put(vertices).flip(), GL_STATIC_DRAW);
            glVertexPointer(2, GL_FLOAT, 0, 0L);

            glViewport(spotConfig.getViewportX(), spotConfig.getViewportY(), fbWidth, fbHeight);
            float aspect = (float) fbWidth / (float) fbHeight;
            float halfWorldX = spotConfig.getHalfWorldY() * aspect;
            viewProjMatrix.setOrtho(-halfWorldX, halfWorldX,
                    -spotConfig.getHalfWorldY(), spotConfig.getHalfWorldY(),
                    spotConfig.getzNear(), spotConfig.getzFar());
            glUniformMatrix4fv(vpMatLocation, false, viewProjMatrix.get(matrixBuffer));

            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
            glDrawElements(GL_TRIANGLES, spotConfig.getVertexCount(), GL_UNSIGNED_INT, 0L);

            windowManager.swapBuffers();
        }
    } // renderObjects()
} //Driver Class