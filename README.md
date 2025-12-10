# 🎮 Conway's Game of Life - OpenGL Edition

<div align="center">

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![OpenGL](https://img.shields.io/badge/OpenGL-4.3-5586A4?style=for-the-badge&logo=opengl&logoColor=white)
![LWJGL](https://img.shields.io/badge/LWJGL-3.3.6-orange?style=for-the-badge)

*A high-performance, GPU-accelerated implementation of Conway's Game of Life with dynamic rendering*

[Features](#-features) • [Demo](#-demo) • [Installation](#-installation) • [Usage](#-usage) • [Architecture](#-architecture)

</div>

---

## 📖 Overview

This project is a sophisticated implementation of **Conway's Game of Life** built with modern OpenGL rendering techniques. Unlike traditional implementations, this version leverages GPU acceleration through LWJGL (Lightweight Java Game Library) to render cellular automata in real-time with smooth animations and dynamic grid sizing.

### 🎯 What is Conway's Game of Life?

Conway's Game of Life is a cellular automaton devised by mathematician John Conway. It's a zero-player game where cells on a grid evolve based on simple rules:

- **Birth**: A dead cell with exactly 3 alive neighbors becomes alive
- **Survival**: An alive cell with 2 or 3 alive neighbors stays alive
- **Death**: All other cells die (from loneliness or overcrowding)

Despite these simple rules, the Game of Life exhibits complex emergent behavior, making it a fascinating study in computational biology and complexity theory.

---

## ✨ Features

### 🚀 Core Features
- **GPU-Accelerated Rendering**: Uses OpenGL 4.3 for high-performance visualization
- **Dynamic Grid Sizing**: Automatically calculates optimal tile sizes based on window dimensions
- **Ping-Pong Buffer Architecture**: Efficient state management using double buffering
- **File I/O Support**: Load initial patterns from text files
- **Toroidal Topology**: Edges wrap around (cells on borders interact with opposite side)
- **Real-Time Animation**: Smooth frame-by-frame evolution with configurable speed

### 🎨 Visual Features
- **High Contrast Display**: Pink/magenta background with dark green alive cells
- **Anti-Aliasing**: 4x MSAA for smooth edges
- **Responsive Design**: Adapts to window resizing
- **Customizable Colors**: Easy-to-modify color scheme via shader uniforms

### 🏗️ Technical Features
- **Modular Architecture**: Clean separation between rendering and simulation logic
- **Shader-Based Rendering**: Custom GLSL vertex and fragment shaders
- **Efficient Memory Management**: VAO/VBO/EBO buffer optimization
- **Comprehensive Testing**: 29 unit tests with 96.6% pass rate

---

## 🎬 Demo

### Visual Examples

```
Initial Pattern (Glider):       After 10 Generations:
·····                          ····█
·█···                          ··█·█
··██·              →           ···██
·██··                          ·····
·····                          ·····
```

### Supported Patterns
- **Gliders**: Small spaceships that travel across the grid
- **Blinkers**: Oscillators that alternate between two states
- **Blocks**: Static structures that never change
- **Custom Patterns**: Load any pattern from a text file

---

## 🛠️ Installation

### Prerequisites

- **Java 25** (or compatible JDK 19+)
- **Gradle 9.1.0+**
- **OpenGL 4.3+ compatible graphics card**

### Platform Support
- ✅ Windows (natives-windows)
- ✅ macOS (natives-macos)
- ✅ Linux (natives-linux)

### Quick Start

1. **Clone the repository**
```bash
git clone https://github.com/yourusername/game-of-life-opengl.git
cd game-of-life-opengl
```

2. **Build with Gradle**
```bash
./gradlew build
```

3. **Run the application**
```bash
./gradlew run --args="gol_input_1.txt"
```

Or specify your own input file:
```bash
./gradlew run --args="path/to/your/pattern.txt"
```

---

## 📋 Usage

### Input File Format

The application accepts text files with the following format:

```
<DEFAULT_VALUE>
<ROWS> <COLS>
<ROW_INDEX> <COL_OFFSET> <VALUE1> <VALUE2> ...
```

**Example** (`gol_input_1.txt`):
```
0
16 16
0  0 0 0 0 1 1 0 1 1 0 1 1 1 0 1 0 1
1  0 0 0 0 1 0 0 0 1 0 1 0 0 1 1 1 0
2  0 0 1 1 1 0 0 1 0 0 0 0 0 1 0 0 0
...
```

Where:
- `0` = Dead cell
- `1` = Alive cell
- First line: Default value for unspecified cells
- Second line: Grid dimensions (rows x columns)
- Remaining lines: Row data with row index, column offset, and cell values

### Controls

- **ESC**: Close the application
- **Window Resize**: Grid automatically adjusts to new dimensions

### Configuration

Modify constants in `SlSpot.java` to customize the experience:

```java
// Window settings
public static int WIN_WIDTH = 1600;
public static int WIN_HEIGHT = 1600;

// Rendering settings
public static final int TILE_LENGTH = 50;      // Tile size in pixels
public static final int TILE_PADDING = 50;     // Space between tiles
public static final int SLEEP_INTERVAL = 0;    // Frame delay (ms)
```

---

## 🏛️ Architecture

### Project Structure

```
Assignment_5/
├── src/main/java/
│   ├── pkgDriver/
│   │   ├── Driver.java              # Application entry point
│   │   └── SlSpot.java              # Configuration constants
│   ├── pkgSlRenderEngine/
│   │   ├── SlRenderer.java          # Abstract renderer base
│   │   ├── SlCARenderer.java        # Game of Life renderer
│   │   ├── SlCamera.java            # Orthographic camera
│   │   └── SlShaderObject.java      # GLSL shader wrapper
│   └── pkgSlUtils/
│       ├── SlGoLArray.java          # Game of Life logic
│       ├── SlPingPongArray.java     # Double-buffer state manager
│       ├── SlIntArray.java          # 2D integer array utilities
│       ├── SlRandomArray.java       # Fisher-Yates shuffling
│       ├── SlWindowManager.java     # GLFW window wrapper
│       └── SlRCPair.java            # Row-column coordinate pair
├── assets/shaders/
│   ├── vs_0.glsl                    # Vertex shader
│   └── fs_0.glsl                    # Fragment shader
└── src/test/java/                   # Unit tests (29 tests)
```

### Core Components

#### 🎮 Rendering Pipeline
1. **SlCARenderer**: Manages OpenGL rendering loop
   - Generates vertex arrays for grid cells
   - Updates VBO data each frame
   - Draws only alive cells (dead cells show background)

2. **Shader System**: 
   - Position-only vertices (x, y, z)
   - Color applied via uniform (not per-vertex)
   - Orthographic projection for 2D view

3. **Buffer Management**:
   - VAO (Vertex Array Object) for state
   - VBO (Vertex Buffer Object) for positions (dynamic)
   - EBO (Element Buffer Object) for indices (static)

#### 🧬 Simulation Logic
1. **SlGoLArray**: High-level Game of Life interface
   - Wraps ping-pong buffer system
   - Implements classic Conway rules
   - Handles file I/O

2. **SlPingPongArray**: Efficient state management
   - Maintains two grids (live and next)
   - Swaps pointers after each generation
   - Implements toroidal wrap-around

3. **Neighbor Counting**:
   - Moore neighborhood (8-neighbors)
   - Toroidal boundary conditions
   - O(1) lookup per cell

### Rendering Flow

```
┌─────────────┐
│  Load File  │
└──────┬──────┘
       │
       ▼
┌─────────────────────┐
│  Initialize OpenGL  │
│  • Create VAO/VBO   │
│  • Compile Shaders  │
│  • Setup Camera     │
└──────┬──────────────┘
       │
       ▼
┌─────────────────────┐
│   Render Loop       │◄────────┐
│  1. Clear buffers   │         │
│  2. For each cell:  │         │
│     • Check state   │         │
│     • Draw if alive │         │
│  3. Swap buffers    │         │
│  4. Update GoL      │         │
└──────┬──────────────┘         │
       │                        │
       └────────────────────────┘
```

---

## 🧪 Testing

The project includes comprehensive unit tests covering:

- **SlIntArray**: Basic array operations, bounds checking, cloning
- **Neighbor Detection**: Immediate and second-ring neighbors
- **SlPingPongArray**: Swap functionality, cell state management
- **Neighbor Sum**: Count validation for various patterns
- **SlRandomArray**: Fisher-Yates shuffling
- **Integration Tests**: File I/O and randomization

### Run Tests
```bash
./gradlew test
```

**Current Test Results**: 28/29 passing (96.6%)

---

## 🎨 Customization

### Change Colors

Edit `SlCARenderer.java`:

```java
// Background color (RGBA)
private static final float[] BG_COLOR = { 1.0f, 0.0f, 1.0f, 1.0f }; // Pink

// Alive cell color
private static final Vector4f ALIVE_CELL_COLOR = 
    new Vector4f(0.0f, 0.3f, 0.0f, 1.0f); // Dark green
```

### Adjust Speed

Modify `SlSpot.java` in `pkgSlRenderEngine`:

```java
public static final int SLEEP_INTERVAL = 100; // 100ms delay = 10 FPS
```

### Create Custom Patterns

Create a `.txt` file following the input format and reference it when running:

```bash
./gradlew run --args="my_custom_pattern.txt"
```

---

## 🔧 Technical Details

### Dependencies

- **LWJGL 3.3.6**: Window management, OpenGL bindings, STB image loading
- **JOML 1.10.5**: Java OpenGL Math Library for matrix operations
- **JUnit 5**: Testing framework

### OpenGL Features Used

- Vertex Array Objects (VAO)
- Vertex Buffer Objects (VBO)
- Element Buffer Objects (EBO)
- GLSL Shaders (Version 430 core)
- Orthographic Projection
- Blending (transparency support)
- Depth Testing
- MSAA (4x anti-aliasing)

### Performance Characteristics

- **Time Complexity**: O(rows × cols) per generation
- **Space Complexity**: O(rows × cols) for dual buffers
- **Rendering**: GPU-accelerated, framerate independent of grid size (up to VBO limits)

---

## 📚 Learning Resources

### Game of Life
- [Wikipedia: Conway's Game of Life](https://en.wikipedia.org/wiki/Conway%27s_Game_of_Life)
- [LifeWiki Pattern Collection](https://conwaylife.com/wiki/Main_Page)

### OpenGL & LWJGL
- [LWJGL Documentation](https://www.lwjgl.org/)
- [LearnOpenGL Tutorials](https://learnopengl.com/)

### Cellular Automata
- [Wolfram MathWorld: Cellular Automaton](https://mathworld.wolfram.com/CellularAutomaton.html)

---

## 🐛 Known Issues

1. **ULT_132 Test Failure**: Corner cell neighbor count with toroidal wrap-around needs verification
2. **macOS OpenGL**: May require additional configuration due to Metal/OpenGL compatibility layer

---

## 🚀 Future Enhancements

- [ ] Interactive cell editing (click to toggle states)
- [ ] Pattern library browser
- [ ] Multiple color schemes
- [ ] Generation counter display
- [ ] Speed control UI
- [ ] Export patterns to file
- [ ] Rule customization (B/S notation)
- [ ] Hexagonal grid support
- [ ] WebGL port for browser playback

## 👤 Author

**Zyale Brown-Sanger**  
CSC 133 - Fall 2025 - Section 10

---

## 🙏 Acknowledgments

- **Professor**: Course instruction and assignment design
- **John Conway**: For creating the Game of Life
- **LWJGL Team**: For excellent Java-OpenGL bindings
- **JOML Contributors**: For the math library

---

<div align="center">

### ⭐ If you found this project interesting, please consider giving it a star!

**Made with ❤️ and lots of ☕**

</div>
