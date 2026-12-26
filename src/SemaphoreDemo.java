import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

/** Demonstrates how a semaphore limits concurrent access to a resource. */
public final class SemaphoreDemo {
    private static final int WORKERS = 6;
    private static final int PERMITS = 2;

    public static void main(String[] args) throws InterruptedException {
        Semaphore resource = new Semaphore(PERMITS, true);
        AtomicInteger active = new AtomicInteger();
        AtomicInteger maximumActive = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1);
        Thread[] workers = new Thread[WORKERS];

        for (int i = 0; i < WORKERS; i++) {
            final int workerId = i + 1;
            workers[i] = new Thread(() -> {
                try {
                    start.await();
                    resource.acquire();
                    int nowActive = active.incrementAndGet();
                    maximumActive.accumulateAndGet(nowActive, Math::max);
                    try {
                        System.out.printf("Worker %d entered (%d active)%n", workerId, nowActive);
                        Thread.sleep(150);
                    } finally {
                        active.decrementAndGet();
                        resource.release();
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }, "semaphore-worker-" + workerId);
            workers[i].start();
        }

        start.countDown();
        for (Thread worker : workers) worker.join();

        System.out.printf("Maximum simultaneous workers: %d (limit: %d)%n",
                maximumActive.get(), PERMITS);
        if (maximumActive.get() > PERMITS) {
            throw new IllegalStateException("Semaphore permit limit was exceeded.");
        }
    }
}
