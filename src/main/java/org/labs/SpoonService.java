package org.labs;

public interface SpoonService {

    void acquireSpoons(int id) throws InterruptedException;

    void releaseSpoons(int id);
}
