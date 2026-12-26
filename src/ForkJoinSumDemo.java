import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;
import java.util.stream.LongStream;

/** Sums a large array using the Fork/Join divide-and-conquer framework. */
public final class ForkJoinSumDemo {
    private static final int THRESHOLD = 10_000;

    private static final class SumTask extends RecursiveTask<Long> {
        private final long[] values;
        private final int start;
        private final int end;

        SumTask(long[] values, int start, int end) {
            this.values = values;
            this.start = start;
            this.end = end;
        }

        @Override
        protected Long compute() {
            if (end - start <= THRESHOLD) {
                long total = 0;
                for (int i = start; i < end; i++) total += values[i];
                return total;
            }

            int middle = start + (end - start) / 2;
            SumTask left = new SumTask(values, start, middle);
            SumTask right = new SumTask(values, middle, end);
            left.fork();
            long rightResult = right.compute();
            long leftResult = left.join();
            return leftResult + rightResult;
        }
    }

    public static void main(String[] args) {
        long[] values = LongStream.rangeClosed(1, 1_000_000).toArray();
        ForkJoinPool pool = new ForkJoinPool();
        try {
            long result = pool.invoke(new SumTask(values, 0, values.length));
            long expected = 500_000_500_000L;
            System.out.printf("Fork/Join sum: %d%nExpected:      %d%n", result, expected);
            if (result != expected) throw new IllegalStateException("Incorrect sum.");
        } finally {
            pool.shutdown();
        }
    }
}
