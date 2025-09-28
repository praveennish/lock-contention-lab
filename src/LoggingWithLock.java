import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class LoggingWithLock {
    private static final Object lock = new Object();
    private static PrintWriter writer;

    public static void main(String[] args) throws Exception {
        writer = new PrintWriter(new FileWriter("lock-logs.txt", true));
        int threads = 8;
        int messages = 500_000;

        Thread[] workers = new Thread[threads];
        long start = System.nanoTime();

        for (int i = 0; i < threads; i++) {
            workers[i] = new Thread(() -> {
                for (int j = 0; j < messages; j++) {
                    synchronized (lock) {
                        writer.println(Thread.currentThread().getName() + " - message " + j);
                    }
                }
            }, "logger-" + i);
            workers[i].start();
        }

        for (Thread t : workers) t.join();

        long end = System.nanoTime();
        writer.close();

        double secs = (end - start) / 1e9;
        System.out.printf("LoggingWithLock: %d messages in %.2f sec (%.2f msg/sec)%n",
                threads * messages, secs, (threads * messages) / secs);
    }
}
