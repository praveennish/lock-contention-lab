import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.concurrent.ConcurrentLinkedQueue;

public class LoggingWithAsync {
    private static final ConcurrentLinkedQueue<String> queue = new ConcurrentLinkedQueue<>();
    private static volatile boolean running = true;

    public static void main(String[] args) throws Exception {
        int threads = 8;
        int messages = 500_000;
        PrintWriter writer = new PrintWriter(new FileWriter("async-logs.txt", true));

        // background thread flushes queue
        Thread logger = new Thread(() -> {
            while (running || !queue.isEmpty()) {
                String msg;
                while ((msg = queue.poll()) != null) {
                    writer.println(msg);
                }
            }
            writer.close();
        }, "async-logger");
        logger.start();

        Thread[] workers = new Thread[threads];
        long start = System.nanoTime();

        for (int i = 0; i < threads; i++) {
            workers[i] = new Thread(() -> {
                for (int j = 0; j < messages; j++) {
                    queue.add(Thread.currentThread().getName() + " - message " + j);
                }
            }, "logger-" + i);
            workers[i].start();
        }

        for (Thread t : workers) t.join();
        running = false;
        logger.join();

        long end = System.nanoTime();
        double secs = (end - start) / 1e9;
        System.out.printf("LoggingWithAsync: %d messages in %.2f sec (%.2f msg/sec)%n",
                threads * messages, secs, (threads * messages) / secs);
    }
}
