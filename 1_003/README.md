
## Запуск бенчмарка с ошибками
```
public class Concat {
    @Benchmark
    // - не указана явно измеряемая метрика (BenchmarkMode)
    //   по умолчанию измеряется пропускная способность,
    //   но для читаемости лучше явно указать что измеряется
    public void concatBad() {
        // - результат метода не используется
        //   jit компилятор может вырезать его вычисление после встраивания
        // - статическая константа
        //   jit компилятор может развернуть цикл
        concat(50);
    }

    private String concat(int n) {
        String result = "";
        for (int i = 0; i < n; i++) {
            // - статическая константа
            //   после разворачивания цикла jit компилятор
            //   может схлопнуть конкатенацию сразу в итоговую строку 
            result += "a";
        }

        return result;
    }
}
```
```
Result "n1_003.Concat.concatBad":
  1899468.035 ±(99.9%) 17948.955 ops/s [Average]
  (min, avg, max) = (1830295.985, 1899468.035, 1928978.946), stdev = 23961.341
  CI (99.9%): [1881519.080, 1917416.990] (assumes normal distribution)
```

## Запуск исправленного бенчмарка (с gc профайлером)
```
@State(Scope.Thread)
public class Concat {

    // jit компилятор не может считать значения не final полей константами
    private int n = 50;
    private String s = "a";

    @Benchmark
    @BenchmarkMode(Mode.Throughput)
    // убрать лишнее время проведения теста
    @Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
    @Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
    @Fork(3)
    public void concatBenchmark(Blackhole bh) {
        // использовать Blackhole чтобы jit компилятор не вырезал вычисление строки
        bh.consume(concat(n));
    }

    private String concat(int n) {
        String result = "";
        for (int i = 0; i < n; i++) {
            // s не константа и jit компилятор даже при частичном разворачивании цикла
            // не сможет вычислить результат заранее
            result += s;
        }

        return result;
    }
}
```
```
Result "n1_003.Concat.concatBenchmark":
  1243954.174 ±(99.9%) 15404.468 ops/s [Average]
  (min, avg, max) = (1203995.930, 1243954.174, 1259645.243), stdev = 14409.349
  CI (99.9%): [1228549.707, 1259358.642] (assumes normal distribution)

Secondary result "n1_003.Concat.concatBenchmark:·gc.alloc.rate":
  4070.547 ±(99.9%) 50.348 MB/sec [Average]
  (min, avg, max) = (3939.923, 4070.547, 4122.006), stdev = 47.095
  CI (99.9%): [4020.199, 4120.895] (assumes normal distribution)

Secondary result "n1_003.Concat.concatBenchmark:·gc.alloc.rate.norm":
  3432.000 ±(99.9%) 0.001 B/op [Average]
  (min, avg, max) = (3432.000, 3432.000, 3432.000), stdev = 0.001
  CI (99.9%): [3432.000, 3432.000] (assumes normal distribution)

Secondary result "n1_003.Concat.concatBenchmark:·gc.count":
  172.000 ±(99.9%) 0.001 counts [Sum]
  (min, avg, max) = (10.000, 11.467, 13.000), stdev = 0.834
  CI (99.9%): [172.000, 172.000] (assumes normal distribution)

Secondary result "n1_003.Concat.concatBenchmark:·gc.time":
  95.000 ±(99.9%) 0.001 ms [Sum]
  (min, avg, max) = (5.000, 6.333, 8.000), stdev = 0.724
  CI (99.9%): [95.000, 95.000] (assumes normal distribution)
```
```
Benchmark                                    Mode  Cnt        Score       Error   Units
Concat.concatBenchmark                      thrpt   15  1243954.174 ± 15404.468   ops/s
Concat.concatBenchmark:·gc.alloc.rate       thrpt   15     4070.547 ±    50.348  MB/sec
Concat.concatBenchmark:·gc.alloc.rate.norm  thrpt   15     3432.000 ±     0.001    B/op
Concat.concatBenchmark:·gc.count            thrpt   15      172.000              counts
Concat.concatBenchmark:·gc.time             thrpt   15       95.000                  ms
```
gc.alloc.rate.norm стабильно 3432B на тест, значит конкатенация не была вырезана и создавались промежуточные буферы/строки для хранения результатов

## Правила написания бенчмарка

- Benchmark - указать над методом с кодом теста
- BenchmarkMode - указать явно какая метрика измеряется
- Warmup - задать количество/время разогревочных итераций. Начать с 5/1c, увеличить если результаты не стабилизировались
- Measurement - задать количество/время замеряющих итераций. Начать с 5/1c, увеличить если результаты не стабилизировались
- State - указать как состояние разделяется между потоками теста. Для одного потока и при отсутствии необходимости доступа из нескольких потоков использовать Scope.Thread
- Fork - количество повторение теста с созданием нового java процесса. Использовать с @Fork(3), во время разработки допустимо уменьшить 1-2.
- Blackhole - использовать если результат операции в теле бенчмарка не используется, чтобы jit компилятор не вырезал его вычисление

## Шаблон бенчмарка
```
package X;

import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

@State(Scope.Thread)
public class BenchmarkTemplate {

    @Benchmark
    @BenchmarkMode(Mode.Throughput)
    @Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
    @Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
    @Fork(3)
    public void execute(Blackhole bh) {
        // impl
    }
}
```
```
./gradlew jmhJar
```
```
java -jar build/libs/<benchmark>.jar -prof gc
```