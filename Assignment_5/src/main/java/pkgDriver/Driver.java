//Zyale Brown-Sanger
//SECTION 10
//FALL 2025
//LAB_3
package pkgDriver;

import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;
import pkgSlUtils.SlWindowManager;
import pkgDriver.SlSpot;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static pkgDriver.SlSpot.*;

public class Driver {
    private final Matrix4f viewProjMatrix = new Matrix4f();
    private FloatBuffer matrixBuffer;
    private SlWindowManager windowManager;
    private int vpMatLocation;
    private int renderColorLocation;
    // Grid configuration
    private static final int GRID_ROWS = 11;
    private static final int GRID_COLS = 7;
    private static final float SQUARE_SIZE = TILE_LENGTH;
    private static final float GRID_PADDING = TILE_PADDING;
    private static final float GRID_OFFSET = TILE_OFFSET;

    public static void main(String[] myArgs) {
        new Driver().render();
    }
    private float[] getVertices() {
        // Create vertices for all squares in screen space (top-left corner origin)
        int totalSquares = GRID_ROWS * GRID_COLS;
        float[] vertices = new float[totalSquares * 8]; // 4 vertices * 2 coordinates per square

        int vertexIndex = 0;
        for (int row = 0; row < GRID_ROWS; row++) {
            for (int col = 0; col < GRID_COLS; col++) {
                // Calculate position in screen space from top-left
                float x = GRID_OFFSET + col * (SQUARE_SIZE + GRID_PADDING);
                float y = GRID_OFFSET + row * (SQUARE_SIZE + GRID_PADDING);

                // Bottom-left (in screen space, higher Y value)
                vertices[vertexIndex++] = x;
                vertices[vertexIndex++] = y + SQUARE_SIZE;

                // Bottom-right
                vertices[vertexIndex++] = x + SQUARE_SIZE;
                vertices[vertexIndex++] = y + SQUARE_SIZE;

                // Top-right (in screen space, lower Y value)
                vertices[vertexIndex++] = x + SQUARE_SIZE;
                vertices[vertexIndex++] = y;

                // Top-left
                vertices[vertexIndex++] = x;
                vertices[vertexIndex++] = y;
            }
        }

        return vertices;
    }

    private int[] generateIndices() {
        int totalSquares = GRID_ROWS * GRID_COLS;
        int vertexCount = totalSquares * 6; // 6 indices per square
        int[] indices = new int[vertexCount];

        int indexPos = 0;
        for (int i = 0; i < totalSquares; i++) {
            int baseVertex = i * 4;
            // First triangle (CCW winding)
            indices[indexPos++] = baseVertex + 0;
            indices[indexPos++] = baseVertex + 1;
            indices[indexPos++] = baseVertex + 2;
            // Second triangle (CCW winding)
            indices[indexPos++] = baseVertex + 0;
            indices[indexPos++] = baseVertex + 2;
            indices[indexPos++] = baseVertex + 3;
        }
        return indices;
    }

    private void render() {
        try {
            windowManager = new SlWindowManager(WIN_WIDTH, WIN_HEIGHT, WINDOW_TITLE);
            windowManager.initialize();
            renderLoop();
            windowManager.destroy();
        } finally {
            windowManager.terminate();
        }
    }

    private void renderLoop() {
        initOpenGL();
        renderObjects();
    }

    private void initOpenGL() {
        matrixBuffer = BufferUtils.createFloatBuffer(16);

        GL.createCapabilities();

        // Disable depth test and culling for 2D rendering
        glDisable(GL_DEPTH_TEST);
        glDisable(GL_CULL_FACE);

        glClearColor(0.0f, 0.0f, 0.0f, 1.0f);

        int shader_program = glCreateProgram();

        // Vertex shader - simple orthographic projection
        int vs = glCreateShader(GL_VERTEX_SHADER);
        glShaderSource(vs,
                "#version 120\n" +
                        "uniform mat4 viewProjMatrix;\n" +
                        "attribute vec2 position;\n" +
                        "void main() {\n" +
                        "  gl_Position = viewProjMatrix * vec4(position, 0.0, 1.0);\n" +
                        "}");
        glCompileShader(vs);

        // Check shader compilation
        if (glGetShaderi(vs, GL_COMPILE_STATUS) == GL_FALSE) {
            System.err.println("Vertex shader compilation failed:");
            System.err.println(glGetShaderInfoLog(vs));
        }

        glAttachShader(shader_program, vs);

        // Fragment shader
        int fs = glCreateShader(GL_FRAGMENT_SHADER);
        glShaderSource(fs,
                "#version 120\n" +
                        "uniform vec3 color;\n" +
                        "void main() {\n" +
                        "  gl_FragColor = vec4(color, 1.0);\n" +
                        "}");
        glCompileShader(fs);

        // Check shader compilation
        if (glGetShaderi(fs, GL_COMPILE_STATUS) == GL_FALSE) {
            System.err.println("Fragment shader compilation failed:");
            System.err.println(glGetShaderInfoLog(fs));
        }

        glAttachShader(shader_program, fs);

        glLinkProgram(shader_program);

        // Check program linking
        if (glGetProgrami(shader_program, GL_LINK_STATUS) == GL_FALSE) {
            System.err.println("Shader program linking failed:");
            System.err.println(glGetProgramInfoLog(shader_program));
        }

        glUseProgram(shader_program);

        vpMatLocation = glGetUniformLocation(shader_program, "viewProjMatrix");
        renderColorLocation = glGetUniformLocation(shader_program, "color");

        System.out.println("Shader program created successfully");
        System.out.println("vpMatLocation: " + vpMatLocation);
        System.out.println("renderColorLocation: " + renderColorLocation);
    }

    private void renderObjects() {
        int vbo = glGenBuffers();
        int ibo = glGenBuffers();

        float[] vertices = getVertices();
        int[] indices = generateIndices();

        System.out.println("Total vertices: " + vertices.length);
        System.out.println("Total indices: " + indices.length);
        System.out.println("Grid: " + GRID_ROWS + "x" + GRID_COLS + " = " + (GRID_ROWS * GRID_COLS) + " squares");

        // Upload vertex data
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, BufferUtils.
                createFloatBuffer(vertices.length).
                put(vertices).flip(), GL_STATIC_DRAW);

        // Upload index data
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ibo);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, BufferUtils.
                createIntBuffer(indices.length).
                put(indices).flip(), GL_STATIC_DRAW);

        // Set white color
        glUniform3f(renderColorLocation, 1.0f, .5f, 1.0f);

        int frameCount = 0;
        while (!windowManager.shouldClose()) {
            windowManager.pollEvents();

            int[] w = new int[1], h = new int[1];
            windowManager.getFramebufferSize(w, h);
            int fbWidth = Math.max(1, w[0]);
            int fbHeight = Math.max(1, h[0]);

            glViewport(0, 0, fbWidth, fbHeight);

            // Set up orthographic projection (0,0 at top-left, matching screen coordinates)
            viewProjMatrix.identity();
            viewProjMatrix.ortho(0, fbWidth, fbHeight, 0, -1, 1);
            glUniformMatrix4fv(vpMatLocation, false, viewProjMatrix.get(matrixBuffer));

            glClear(GL_COLOR_BUFFER_BIT);

            // Bind vertex buffer and set up vertex attribute
            glBindBuffer(GL_ARRAY_BUFFER, vbo);
            glEnableVertexAttribArray(0);
            glVertexAttribPointer(0, 2, GL_FLOAT, false, 0, 0);

            // Bind index buffer and draw
            glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ibo);
            glDrawElements(GL_TRIANGLES, indices.length, GL_UNSIGNED_INT, 0);

            glDisableVertexAttribArray(0);

            windowManager.swapBuffers();

            if (frameCount == 0) {
                System.out.println("First frame rendered. Window size: " + fbWidth + "x" + fbHeight);
            }
            frameCount++;
        }

        System.out.println("Rendered " + frameCount + " frames");
    }
}