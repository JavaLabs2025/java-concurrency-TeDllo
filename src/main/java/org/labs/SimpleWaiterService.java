package org.labs;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

public class SimpleWaiterService implements WaiterService {

    private final ExecutorService waitersPool;
    private final AtomicInteger totalFood;

    private final int initialFood;

    public SimpleWaiterService(
        int waitersNumber,
        int totalFood
    ) {
        this.waitersPool = Executors.newFixedThreadPool(waitersNumber);
        this.initialFood = totalFood;
        this.totalFood = new AtomicInteger(totalFood);
    }

    public Future<Boolean> getFood(int id) {
        return waitersPool.submit(new WaiterJob());
    }

    public void shutdown() {
        waitersPool.shutdown();
    }

    public class WaiterJob implements Callable<Boolean> {

        @Override
        public Boolean call() {
            var remainingFood = totalFood.decrementAndGet();
            if (remainingFood < 0) {
                totalFood.set(0);
                return false;
            }
            notice(remainingFood);
            return true;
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
}
