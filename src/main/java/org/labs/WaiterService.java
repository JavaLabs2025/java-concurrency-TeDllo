package org.labs;

import java.util.concurrent.Future;

public interface WaiterService {

    Future<Boolean> getFood(int id) throws InterruptedException;

    void shutdown();

}
