//Zyale Brown-Sanger
//FALL 2025
//LAB_5
//SECTION 10
package pkgSlUtils;

import java.util.Random;

public class SlRandomArray {
    private final Random rng;

    public SlRandomArray() {
        this(System.currentTimeMillis());
    }

    public SlRandomArray(long seed) {
        this.rng = new Random(seed);
    }

    public void randomizeIntegerArray(int[] a) {
        for (int i = a.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int tmp = a[i];
            a[i] = a[j];
            a[j] = tmp;
        }
    }

    public int[] getRandomizedIntegerArray(int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i;
        randomizeIntegerArray(a);
        return a;
    }

    public int nextInt(int minIncl, int maxExcl) {
        if (maxExcl <= minIncl) return minIncl;
        return minIncl + rng.nextInt(maxExcl - minIncl);
    }
}