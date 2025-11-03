//Zyale Brown-Sanger
//Section 10
//FALL 2025
package pkgDriver;


import pkgSlUtils.SlIntArray;
import pkgSlUtils.SlPingPongArray;
import pkgSlUtils.SlRCPair;
import pkgSlUtils.SlRandomArray;

public class Driver {
    public static void main(String[] myArgs) {
        final int ROW1 = 5, COL1 = 10, ROW2 = 7, COL2 = 19;
        SlIntArray myIntArray = new SlIntArray(ROW1, COL1);
        SlPingPongArray myPingPongArray = new SlPingPongArray(ROW2, COL2);
        SlRandomArray myRandomArray = new SlRandomArray();
        SlRCPair myRCP = new SlRCPair(ROW1, ROW2);

        System.out.println("Test ended!");

    }  //  public static void main(String[] myArgs)
}  //  public class Driver


