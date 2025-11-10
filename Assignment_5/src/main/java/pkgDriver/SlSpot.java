//Zyale Brown-Sanger
//FALL 2025
//LAB_5
//SECTION 10
package pkgDriver;

import org.lwjgl.Version;

public class SlSpot {
    public static int WIN_WIDTH = 1600, WIN_HEIGHT = 1600;
    public static String WINDOW_TITLE = "CSC 133";

    public static final int TILE_LENGTH = 50;
    public static final int TILE_OFFSET = 50;
    public static final int TILE_PADDING = 50;

    public static final float FRUSTUM_LEFT = 0.0f, FRUSTUM_RIGHT = (float) WIN_WIDTH,
            FRUSTUM_BOTTOM = 0.0f, FRUSTUM_TOP = (float) WIN_HEIGHT,
            Z_NEAR = 0.0f, Z_FAR = 100.0f;

    public static void printLegalese() {
        System.out.println("(c) California State University at Sacramento, Computer Science Department");
        System.out.println("It is illegal to host this code anywhere outside of csus.edu websites");
        System.out.print(
                "EXCEPT FOR THE PURPOSE OF COURSE WORK AT CSUS BY THE STUDENTS REGISTERED AT THE UNIVERSITY\n");
        System.out.println("LWJGL Version: " + Version.getVersion());
    }

}
