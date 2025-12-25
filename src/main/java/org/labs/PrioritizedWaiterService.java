package org.labs;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.IntStream;

/**
 * У программистов есть кол-во запрошенной еды.
 * Если программист съел больше самого голодного программиста на deltaPercentage, он ожидает.
 * Важно, чтобы еда запрашивалась до ложек.
 */
public class PrioritizedWaiterService implements WaiterService {
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition condition = lock.newCondition();

    private final Semaphore semaphore;
    private final AtomicInteger totalFood;

    private final AtomicIntegerArray requestedFood;

    private final int deltaPercentage;
    private final int initialFood;

    public PrioritizedWaiterService(
        int programmersNumber,
        int waitersNumber,
        int totalFood,
        int deltaPercentage
    ) {
        this.semaphore = new Semaphore(waitersNumber);
        this.totalFood = new AtomicInteger(totalFood);

        this.requestedFood = new AtomicIntegerArray(programmersNumber);
        this.initialFood = totalFood;
        this.deltaPercentage = deltaPercentage;
    }

    public Future<Boolean> getFood(int id) throws InterruptedException {
        lock.lock();
        try {
            while (requestedFood.get(id) - getApproximateMinimalFood() > deltaPercentage * initialFood / 100.0
                && totalFood.get() > 0) {
                condition.await();
            }

            semaphore.acquire();
            var remainingFood = totalFood.decrementAndGet();
            semaphore.release();

            if (remainingFood < 0) {
                totalFood.set(0);
                condition.signalAll();
                return CompletableFuture.completedFuture(false);
            }

            requestedFood.set(id, requestedFood.get(id) + 1);
            notice(remainingFood);

            condition.signalAll();
            return CompletableFuture.completedFuture(true);
        } finally {
            lock.unlock();
        }
    }

    public void shutdown() {
    }

    private int getApproximateMinimalFood() {
        return IntStream.range(0, requestedFood.length()).map(requestedFood::get).min().orElse(0);
    }

    private void notice(int remainingFood) {
        int chunkNumber = 5;
        int chunkSize = initialFood / chunkNumber;
        if ((remainingFood + 1) % chunkSize == 0) {
            int currentChunkNumber = chunkNumber - (remainingFood + 1) / chunkSize;
            System.out.println(100 / chunkNumber * currentChunkNumber + "% completed");
            System.out.flush();
        }
    }
}
