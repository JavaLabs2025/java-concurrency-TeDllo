package org.labs;

import lombok.Getter;

import java.util.Random;
import java.util.concurrent.ExecutionException;

public class Programmer implements Runnable {

    private final WaiterService waiterService;
    private final SpoonService spoonService;
    private final CafeConfig config;

    private final Random random = new Random();
    
    private final int id;
    @Getter
    private int eatenFood;

    public Programmer(
        WaiterService waiterService,
        SpoonService spoonService,
        int id,
        CafeConfig config
    ) {
        this.waiterService = waiterService;
        this.spoonService = spoonService;
        this.id = id;
        this.config = config;
    }

    @Override
    public void run() {
        try {
            while (true) {
                discuss();
                if (!waiterService.getFood(id).get()) {
                    break;
                }
                spoonService.acquireSpoons(id);
                eat();
                spoonService.releaseSpoons(id);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
    
    private void discuss() throws InterruptedException {
        var waitTime = random.nextInt(config.getMinDiscussTimeInMillis(), config.getMaxDiscussTimeInMillis());
        Thread.sleep(waitTime);
    }

    private void eat() throws InterruptedException {
        eatenFood++;
        var eatTime = random.nextInt(config.getMinEatTimeInMillis(), config.getMaxEatTimeInMillis());
        Thread.sleep(eatTime);
    }

}
