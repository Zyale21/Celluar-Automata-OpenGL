package pkgSlRenderEngine;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL;
import pkgSlUtils.SlWindowManager;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

public abstract class SlRenderer {
    // Constants
    protected static final int MAX_SHADER_OBJECTS = 10;

    // OpenGL identifiers
    protected int vaoID;
    protected int vboID;
    protected int eboID;
    protected IntBuffer VertexIndicesBuffer;

    // Shader management
    protected SlShaderObject[] shaderObjects;
    protected int currentShaderIndex;
    protected boolean SET_SHADER;

    // Grid/Tile dimensions
    protected int tileRows;
    protected int tileCols;
    protected int tileWidth;
    protected int tileHeight;

    // Vertex management
    protected float[] vertexFloatsArray;
    protected int[] vertexIndicesArray;
    protected int FPV; // Floats Per Vertex (3 for x,y,z)
    protected int VPT; // Vertices Per Tile (4 for quad)
    protected int IPT; // Indices Per Tile (6 for two triangles)
    protected boolean updateVertexArray;

    // Index management
    protected int vtoIndex; // vertex to index
    protected int vpoIndex; // vertex point index

    // Components
    protected SlWindowManager my_wm;
    protected SlCamera my_camera;

    // Color uniform
    protected org.joml.Vector4f COLOR_FACTOR;

    /**
     * Base constructor for renderer
     */
    public SlRenderer(SlWindowManager wm, SlCamera camera) {
        this.my_wm = wm;
        this.my_camera = camera;
        this.shaderObjects = new SlShaderObject[MAX_SHADER_OBJECTS];
        this.currentShaderIndex = 0;
        this.SET_SHADER = false;
        this.updateVertexArray = true;
        this.COLOR_FACTOR = new org.joml.Vector4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    /**
     * Initialize OpenGL context and capabilities
     */
    public void initOpenGL() {
        my_wm.initialize();
        GL.createCapabilities();

        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        glEnable(GL_DEPTH_TEST);
        glDepthFunc(GL_LEQUAL);
    }

    /**
     * Abstract method for initializing rendering setup
     */
    public abstract void initRendering(int rows, int cols);

    /**
     * Abstract method for rendering the scene
     */
    public abstract void renderScene();

    /**
     * Set grid dimensions
     */
    public void setRowsCols(int rows, int cols) {
        this.tileRows = rows;
        this.tileCols = cols;
    }

    /**
     * Get grid dimensions as [rows, cols]
     */
    public int[] getRowsCols() {
        return new int[] { tileRows, tileCols };
    }

    /**
     * Set tile dimensions
     */
    public void setTileWidthHeight(int width, int height) {
        this.tileWidth = width;
        this.tileHeight = height;
    }

    /**
     * Get tile dimensions as [width, height]
     */
    public int[] getTileWidthHeight() {
        return new int[] { tileWidth, tileHeight };
    }

    /**
     * Set floats per vertex (typically 7: x, y, z, r, g, b, a)
     */
    public void setFloatsPerVertex(int fpv) {
        this.FPV = fpv;
    }

    /**
     * Set vertices per tile (typically 4 for a quad)
     */
    public void setVerticesPerTile(int vpt) {
        this.VPT = vpt;
    }

    /**
     * Set indices per tile (typically 6 for two triangles)
     */
    public void setIndicesPerTile(int ipt) {
        this.IPT = ipt;
    }

    /**
     * Set the update vertex array status
     */
    public void setUpdateVertexArrayStatus(boolean status) {
        this.updateVertexArray = status;
    }

    /**
     * Set the shader selection status
     */
    public void setSetShaderStatus(boolean status) {
        this.SET_SHADER = status;
    }

    /**
     * Get shader status
     */
    public boolean getSetShaderStatus() {
        return SET_SHADER;
    }

    /**
     * Set color factor for rendering
     */
    public void setColorFactor(org.joml.Vector4f color) {
        this.COLOR_FACTOR = color;
    }

    /**
     * Create and compile a shader object
     */
    public SlShaderObject createShaderObject(String vsFile, String fsFile, int index) {
        if (index >= 0 && index < MAX_SHADER_OBJECTS) {
            shaderObjects[index] = new SlShaderObject(vsFile, fsFile);
            shaderObjects[index].compile_shader();
            return shaderObjects[index];
        }
        return null;
    }

    /**
     * Create shader with automatic index assignment
     */
    public SlShaderObject createShaderObject(String vsFile, String fsFile, String texName, int texSlot) {
        SlShaderObject shader = createShaderObject(vsFile, fsFile, currentShaderIndex);
        if (shader != null) {
            shader.loadTexture(texName, texSlot);
        }
        return shader;
    }

    /**
     * Set current shader by index
     */
    public void setCurrentShaderOpIndex(int index, boolean useShader) {
        if (index >= 0 && index < MAX_SHADER_OBJECTS && shaderObjects[index] != null) {
            this.currentShaderIndex = index;
            if (useShader) {
                shaderObjects[index].set_shader_program();
            }
        }
    }

    /**
     * Set the shader object at a specific index
     */
    public boolean setShaderObject(int index, SlShaderObject shader) {
        if (index >= 0 && index < MAX_SHADER_OBJECTS) {
            shaderObjects[index] = shader;
            return true;
        }
        return false;
    }

    /**
     * Generate and allocate vertex array
     */
    public void generateVertexArray() {
        int totalVertices = tileRows * tileCols * VPT;
        int totalFloats = totalVertices * FPV;
        vertexFloatsArray = new float[totalFloats];
    }

    /**
     * Reset vertex array to zeros
     */
    public void resetVertexFloatsArray() {
        if (vertexFloatsArray != null) {
            java.util.Arrays.fill(vertexFloatsArray, 0.0f);
        }
    }

    /**
     * Set the vertices array directly
     */
    public void setVerticesArray(float[] vertices) {
        this.vertexFloatsArray = vertices;
    }

    /**
     * Fill vertex coordinates for a specific tile (position only)
     */
    public int fillVertexCoordinates(int row, int col, int startIndex) {
        // Calculate tile position
        float x = col * tileWidth;
        float y = row * tileHeight;

        // Quad vertices (x, y, z only - no color in vertex data)
        // Bottom-left
        vertexFloatsArray[startIndex++] = x;
        vertexFloatsArray[startIndex++] = y;
        vertexFloatsArray[startIndex++] = 0.0f;

        // Bottom-right
        vertexFloatsArray[startIndex++] = x + tileWidth;
        vertexFloatsArray[startIndex++] = y;
        vertexFloatsArray[startIndex++] = 0.0f;

        // Top-right
        vertexFloatsArray[startIndex++] = x + tileWidth;
        vertexFloatsArray[startIndex++] = y + tileHeight;
        vertexFloatsArray[startIndex++] = 0.0f;

        // Top-left
        vertexFloatsArray[startIndex++] = x;
        vertexFloatsArray[startIndex++] = y + tileHeight;
        vertexFloatsArray[startIndex++] = 0.0f;

        return startIndex;
    }

    /**
     * Generate index array for all tiles
     */
    public void setIndexArray(int[] indices) {
        this.vertexIndicesArray = indices;
    }

    /**
     * Reset vertex indices array
     */
    public void resetVertexIndicesArray() {
        if (vertexIndicesArray != null) {
            java.util.Arrays.fill(vertexIndicesArray, 0);
        }
    }

    /**
     * Fill indices array for rendering
     */
    public void fillIndicesArray(int row, int col, int startIdx, int baseVertex) {
        // Two triangles per quad
        // Triangle 1: 0, 1, 2
        vertexIndicesArray[startIdx++] = baseVertex + 0;
        vertexIndicesArray[startIdx++] = baseVertex + 1;
        vertexIndicesArray[startIdx++] = baseVertex + 2;

        // Triangle 2: 2, 3, 0
        vertexIndicesArray[startIdx++] = baseVertex + 2;
        vertexIndicesArray[startIdx++] = baseVertex + 3;
        vertexIndicesArray[startIdx++] = baseVertex + 0;
    }

    /**
     * Flip/swap vertex array (ping-pong pattern)
     */
    public void flipVertexArray() {
        vtoIndex = (vtoIndex == 0) ? 1 : 0;
    }

    /**
     * Flip/swap index array (ping-pong pattern)
     */
    public void flipIndexArray() {
        vpoIndex = (vpoIndex == 0) ? 1 : 0;
    }

    /**
     * Load uniform variables to shader (matches shader uniform names)
     */
    public void loadUniformVariables() {
        if (shaderObjects[currentShaderIndex] != null) {
            shaderObjects[currentShaderIndex].set_shader_program();
            shaderObjects[currentShaderIndex].loadMatrix4f("uProjMatrix", my_camera.getProjectionMatrix());
            shaderObjects[currentShaderIndex].loadMatrix4f("uViewMatrix", my_camera.getViewMatrix());
            shaderObjects[currentShaderIndex].loadVector4f("COLOR_FACTOR", COLOR_FACTOR);
        }
    }

    /**
     * Render the vertex buffer
     */
    public void renderVertexBuffer() {
        glBindVertexArray(vaoID);
        glDrawElements(GL_TRIANGLES, tileRows * tileCols * IPT, GL_UNSIGNED_INT, 0);
        glBindVertexArray(0);
    }
}