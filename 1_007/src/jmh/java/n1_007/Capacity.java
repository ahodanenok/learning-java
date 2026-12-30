package n1_007;

import java.util.HashMap;
import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@State(Scope.Thread)
public class Capacity {

    private int n = 1_000_000;
    private int capacity = n * 2;
    private String v = "a";

    @Benchmark
    public HashMap<Integer, String> defaultCapacity() {
        HashMap<Integer, String> map = new HashMap<>();
        for (int i = 0; i < n; i++) {
            map.put(i, v);
        }

        return map;
    }

    @Benchmark
    public HashMap<Integer, String> explicitCapacity() {
        HashMap<Integer, String> map = new HashMap<>(capacity);
        for (int i = 0; i < n; i++) {
            map.put(i, v);
        }

        return map;
    }
}
