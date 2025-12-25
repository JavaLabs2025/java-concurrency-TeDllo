package org.labs;

import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.IntStream;

/**
 * Позволяет взять левую ложку n - 1 раз.
 * Предотвращает ситуацию, когда все n программистов взяли левую ложку.
 */
public class LimitedSpoonService implements SpoonService {

    private final int spoonCount;
    private final List<ReentrantLock> spoonLocks;
    private final Semaphore semaphore;

    public LimitedSpoonService(int spoonCount) {
        this.spoonCount = spoonCount;
        this.spoonLocks = IntStream.range(0, spoonCount)
            .mapToObj(i -> new ReentrantLock())
            .toList();
        this.semaphore = new Semaphore(spoonCount - 1, true);
    }

    @Override
    public void acquireSpoons(int id) throws InterruptedException {
        semaphore.acquire();
        spoonLocks.get(id).lock();
        spoonLocks.get((id + 1) % spoonCount).lock();
    }

    @Override
    public void releaseSpoons(int id) {
        spoonLocks.get((id + 1) % spoonCount).unlock();
        spoonLocks.get(id).unlock();
        semaphore.release();
    }

}
