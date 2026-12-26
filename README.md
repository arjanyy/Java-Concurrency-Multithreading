# Java Concurrency and Multithreading Exercises

A small, self-contained Java practice collection covering the concurrency topics studied during Computer Science coursework: race conditions, synchronization, `AtomicInteger`, semaphores, and the Fork/Join framework.

> This repository is a cleaned-up learning collection prepared from the topics documented in the author's project notes/CV. It is not claimed to be a byte-for-byte copy of the original classroom files.

## Examples

| File | Concept | What to observe |
|---|---|---|
| `CounterComparison.java` | Race condition, `synchronized`, `AtomicInteger` | The unsynchronized counter may lose increments; the two thread-safe versions must reach the expected total. |
| `SemaphoreDemo.java` | `Semaphore` | Six workers share a resource, but no more than two may enter the critical section at once. |
| `ForkJoinSumDemo.java` | `ForkJoinPool`, `RecursiveTask` | A large sum is split into smaller tasks and combined. |

## Requirements

- JDK 17 or newer
- No external libraries

## Compile and run

From the repository root:

```bash
mkdir -p out
javac --release 17 -encoding UTF-8 -d out src/*.java
java -cp out CounterComparison
java -cp out SemaphoreDemo
java -cp out ForkJoinSumDemo
```

## Expected checks

- `CounterComparison`: synchronized and atomic counters both equal `800000`. The unsynchronized result is intentionally nondeterministic.
- `SemaphoreDemo`: maximum simultaneous workers never exceeds `2`.
- `ForkJoinSumDemo`: result equals `500000500000`.

## Learning notes

- A race condition occurs when concurrent operations access shared mutable state and the result depends on timing.
- `synchronized` provides mutual exclusion for a monitor.
- `AtomicInteger` offers atomic operations for a single integer value.
- A semaphore manages a fixed number of permits for a limited resource.
- Fork/Join recursively splits a task, computes subproblems, and combines their results.

## Author and AI assistance

Prepared for Arjanit Gojani's Computer Science learning portfolio. ChatGPT was used to help organize, review, and document the examples. The author should review each example and adapt it to the exact original coursework before submitting it as assessed work.
