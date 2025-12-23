package org.labs;

import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.IntStream;

/**
 * Ложки нумеруются.
 * Все программисты берут ложку сначала с наименьшим номером, затем с наибольшим.
 */
public class OrderedSpoonService implements SpoonService {

    private final int spoonCount;
    private final List<ReentrantLock> spoonLocks;

    public OrderedSpoonService(int spoonCount) {
        this.spoonCount = spoonCount;
        this.spoonLocks = IntStream.range(0, spoonCount)
            .mapToObj(i -> new ReentrantLock())
            .toList();
    }

    public void acquireSpoons(int id) {
        int first = id;
        int second = (id + 1) % spoonCount;

        if (first > second) {
            int temp = first;
            first = second;
            second = temp;
        }

        spoonLocks.get(first).lock();
        spoonLocks.get(second).lock();
    }

    public void releaseSpoons(int id) {
        int first = id;
        int second = (id + 1) % spoonCount;

        if (first > second) {
            int temp = first;
            first = second;
            second = temp;
        }

        spoonLocks.get(second).unlock();
        spoonLocks.get(first).unlock();
    }

}
