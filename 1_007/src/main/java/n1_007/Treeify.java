package n1_007;

import java.util.HashMap;

public class Treeify {

    private static final String v = "a";

    public static void main(String... args) {
        HashMap<Point, String> map = new HashMap<>();
        map.put(new Point(1, 1), v);
        map.put(new Point(1, 2), v);
        map.put(new Point(1, 3), v);
        map.put(new Point(1, 4), v);
        map.put(new Point(1, 5), v);
        map.put(new Point(1, 6), v);
        map.put(new Point(1, 7), v);
        map.put(new Point(2, 1), v);
        map.put(new Point(1, 8), v); // capacity: 16 (по умолчанию)
        // первая попытка treeify:
        // в бакет добавляется 9ый элемент (> TREEIFY_THRESHOLD)
        // но поскольку емкость 16 (< MIN_TREEIFY_CAPACITY)
        // сначала пытается выполнить resize и перераспределить узлы
        // без преобразования бакета в дерево
        map.put(new Point(1, 9), v); // capacity: 32
        // вторая попытка treeify:
        // в бакет добавляется 10ый элемент (> TREEIFY_THRESHOLD)
        // но поскольку емкость 32 (< MIN_TREEIFY_CAPACITY)
        // сначала пытается выполнить resize и перераспределить узлы
        // без преобразования бакета в дерево
        map.put(new Point(1, 10), v); // capacity: 64
        // третья попытка treeify:
        // в бакет добавляется 11ый элемент (> TREEIFY_THRESHOLD)
        // и поскольку емкость 64 (= MIN_TREEIFY_CAPACITY)
        // превращает бакет в дерево (TreeNode)
        map.put(new Point(1, 11), v); // capacity: 64
    }

    private static class Point {

        private final int x;
        private final int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object obj) {
            Point other = (Point) obj;
            return x == other.x && y == other.y;
        }

        @Override
        public int hashCode() {
            return x;
        }
    }
}
