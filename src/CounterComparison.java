import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/** Compares a racy counter with synchronized and atomic counters. */
public final class CounterComparison {
    private static final int THREADS = 8;
    private static final int INCREMENTS_PER_THREAD = 100_000;
    private static final int EXPECTED = THREADS * INCREMENTS_PER_THREAD;

    private static final class PlainCounter {
        private int value;
        void increment() { value++; }
        int value() { return value; }
    }

    private static final class SynchronizedCounter {
        private int value;
        synchronized void increment() { value++; }
        synchronized int value() { return value; }
    }

    private static int runPlainCounter() throws InterruptedException {
        PlainCounter counter = new PlainCounter();
        runWorkers(counter::increment);
        return counter.value();
    }

    private static int runSynchronizedCounter() throws InterruptedException {
        SynchronizedCounter counter = new SynchronizedCounter();
        runWorkers(counter::increment);
        return counter.value();
    }

    private static int runAtomicCounter() throws InterruptedException {
        AtomicInteger counter = new AtomicInteger();
        runWorkers(counter::incrementAndGet);
        return counter.get();
    }

    private static void runWorkers(Runnable action) throws InterruptedException {
        CountDownLatch ready = new CountDownLatch(THREADS);
        CountDownLatch start = new CountDownLatch(1);
        Thread[] workers = new Thread[THREADS];

        for (int i = 0; i < THREADS; i++) {
            workers[i] = new Thread(() -> {
                ready.countDown();
                try {
                    start.await();
                    for (int j = 0; j < INCREMENTS_PER_THREAD; j++) action.run();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }, "counter-worker-" + i);
            workers[i].start();
        }

        ready.await();
        start.countDown();
        for (Thread worker : workers) worker.join();
    }

    public static void main(String[] args) throws InterruptedException {
        int plain = runPlainCounter();
        int synchronizedValue = runSynchronizedCounter();
        int atomic = runAtomicCounter();

        System.out.printf("Expected increments: %d%n", EXPECTED);
        System.out.printf("Unsynchronized counter: %d (may lose updates)%n", plain);
        System.out.printf("Synchronized counter:   %d%n", synchronizedValue);
        System.out.printf("AtomicInteger counter:  %d%n", atomic);

        if (synchronizedValue != EXPECTED || atomic != EXPECTED) {
            throw new IllegalStateException("A thread-safe counter produced an incorrect result.");
        }
    }
}
