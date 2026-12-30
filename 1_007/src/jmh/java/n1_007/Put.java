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
public class Put {
    
    private int n = 10_000;
    private String v = "a";

    @Benchmark
    public HashMap<GoodHash, String> measureGoodHash() {
        HashMap<GoodHash, String> map = new HashMap<>();
        for (int i = 0; i < n; i++) {
            map.put(new GoodHash(i), v);
        }

        return map;
    }

    @Benchmark
    public HashMap<BadHash, String> measureBadHash() {
        HashMap<BadHash, String> map = new HashMap<>();
        for (int i = 0; i < n; i++) {
            map.put(new BadHash(i), v);
        }

        return map;
    }


    private static class GoodHash {

        private final int v;

        GoodHash(int v) {
            this.v = v;
        }

        @Override
        public boolean equals(Object obj) {
            return v == ((GoodHash) obj).v;
        }

        @Override
        public int hashCode() {
            return v;
        }
    }

    private static class BadHash {

        private final int v;

        BadHash(int v) {
            this.v = v;
        }

        @Override
        public boolean equals(Object obj) {
            return v == ((BadHash) obj).v;
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }
}
