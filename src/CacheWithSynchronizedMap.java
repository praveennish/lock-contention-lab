import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class CacheWithSynchronizedMap {
    private static final Map<Integer, Integer> cache =
            Collections.synchronizedMap(new HashMap<>());

    public static void main(String[] args) throws Exception {
        int threads = 8;
        int ops = 1_000_000;

        Thread[] workers = new Thread[threads];
        long start = System.nanoTime();

        for (int i = 0; i < threads; i++) {
            workers[i] = new Thread(() -> {
                for (int j = 0; j < ops; j++) {
                    cache.put(j, j);
                    cache.get(j);
                }
            }, "worker-" + i);
            workers[i].start();
        }

        for (Thread t : workers) t.join();
        long end = System.nanoTime();

        double secs = (end - start) / 1e9;
        System.out.printf("CacheWithSynchronizedMap: %d ops in %.2f sec (%.2f ops/sec)%n",
                threads * ops * 2, secs, (threads * ops * 2) / secs);
    }
}
