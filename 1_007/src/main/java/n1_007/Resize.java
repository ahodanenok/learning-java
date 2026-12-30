package n1_007;

import java.util.HashMap;

public class Resize {
    
    private static int n = 8_000_000;
    private static int showNeighbors = 3;

    public static void main(String... args) {
        long[] times = new long[n];
        Integer[] keys = new Integer[n];
        for (int i = 0; i < n; i++) {
            keys[i] = Integer.valueOf(i);
        }

        int initialCapacity = 16;
        float loadFactor = 0.75f;
        HashMap<Integer, String> map =
            new HashMap<>(initialCapacity, loadFactor);
        for (int i = 0; i < n; i++) {
            Integer k = keys[i];
            long startTime = System.nanoTime();
            map.put(k, "a");
            times[i] = System.nanoTime() - startTime;
        }

        System.out.println("|Номер вставки|Время выполнения (нс)|Resize|");
        System.out.println("|---|---|---|");
        int r = (int) (initialCapacity * loadFactor);
        while (r < n) {
            System.out.println("|...|...||");
            for (int j = showNeighbors; j >= 1; j--) {
                if (r - j >= 0) {
                    System.out.print(r - j + 1);
                    System.out.print("|");
                    System.out.print(times[r - j]);
                    System.out.print("||");
                    System.out.println();
                }
            }
            System.out.print(r + 1);
            System.out.print("|");
            System.out.print(times[r]);
            System.out.print("|x|");
            System.out.println();
            for (int j = 1; j <= showNeighbors; j++) {
                if (r + j < n) {
                    System.out.print(r + j + 1);
                    System.out.print("|");
                    System.out.print(times[r + j]);
                    System.out.print("||");
                    System.out.println();
                }
            }

            r <<= 1;
        }
        if ((r >> 1) + showNeighbors < n) {
            System.out.println("|...|...||");
        }
    }
}
