// Cellular Automata specific renderer: draws a grid of tiles
package pkgSlRenderEngine;

import org.lwjgl.BufferUtils;
import pkgSlUtils.SlWindowManager;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static pkgDriver.SlSpot.*; // reuse TILE_* constants and window defaults

public class SlCARender extends SlRender {
    // Grid configuration
    private final int gridRows;
    private final int gridCols;
    private int vbo;
    private int ibo;
    private int indexCount;

    public SlCARender(SlWindowManager windowManager, int rows, int cols) {
        super(windowManager);
        this.gridRows = rows;
        this.gridCols = cols;
        setRowsCols(rows, cols);
        setUpdateVertexArrayStatus(true);
    }

    @Override
    protected void onInit() {
        vbo = glGenBuffers();
        ibo = glGenBuffers();

        float[] vertices = buildVertices();
        int[] indices = buildIndices();
        indexCount = indices.length;

        FloatBuffer vbuf = BufferUtils.createFloatBuffer(vertices.length);
        vbuf.put(vertices).flip();
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glBufferData(GL_ARRAY_BUFFER, vbuf, GL_STATIC_DRAW);

        IntBuffer ibuf = BufferUtils.createIntBuffer(indices.length);
        ibuf.put(indices).flip();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ibo);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, ibuf, GL_STATIC_DRAW);

        glUniform3f(renderColorLocation, 1.0f, 0.5f, 1.0f);
    }

    @Override
    protected void renderVertexBuffer(int fbWidth, int fbHeight) {
        glBindBuffer(GL_ARRAY_BUFFER, vbo);
        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 2, GL_FLOAT, false, 0, 0);

        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, ibo);
        glDrawElements(GL_TRIANGLES, indexCount, GL_UNSIGNED_INT, 0);
        glDisableVertexAttribArray(0);
    }

    private float[] buildVertices() {
        int totalSquares = gridRows * gridCols;
        float[] vertices = new float[totalSquares * 8];

        int vertexIndex = 0;
        for (int row = 0; row < gridRows; row++) {
            for (int col = 0; col < gridCols; col++) {
                float x = TILE_OFFSET + col * (TILE_LENGTH + TILE_PADDING);
                float y = TILE_OFFSET + row * (TILE_LENGTH + TILE_PADDING);

                vertices[vertexIndex++] = x;                    // BL.x
                vertices[vertexIndex++] = y + TILE_LENGTH;      // BL.y
                vertices[vertexIndex++] = x + TILE_LENGTH;      // BR.x
                vertices[vertexIndex++] = y + TILE_LENGTH;      // BR.y
                vertices[vertexIndex++] = x + TILE_LENGTH;      // TR.x
                vertices[vertexIndex++] = y;                    // TR.y
                vertices[vertexIndex++] = x;                    // TL.x
                vertices[vertexIndex++] = y;                    // TL.y
            }
        }
        return vertices;
    }

    private int[] buildIndices() {
        int totalSquares = gridRows * gridCols;
        int[] indices = new int[totalSquares * 6];
        int indexPos = 0;
        for (int i = 0; i < totalSquares; i++) {
            int base = i * 4;
            indices[indexPos++] = base + 0;
            indices[indexPos++] = base + 1;
            indices[indexPos++] = base + 2;
            indices[indexPos++] = base + 0;
            indices[indexPos++] = base + 2;
            indices[indexPos++] = base + 3;
        }
        return indices;
    }
}
