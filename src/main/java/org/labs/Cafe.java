package org.labs;

import java.util.List;
import java.util.stream.IntStream;

public class Cafe {

    private final WaiterService waiterService;
    private final List<Programmer> programmers;
    private final List<Thread> programmerThreads;

    public Cafe(CafeConfig config, WaiterService waiterService, SpoonService spoonService) {
        this.waiterService = waiterService;
        programmers = IntStream.range(0, config.getProgrammersNumber())
            .mapToObj(id -> new Programmer(waiterService, spoonService, id, config))
            .toList();

        programmerThreads = programmers.stream().map(Thread::new).toList();
    }

    public void start() {
        programmerThreads.forEach(Thread::start);
    }

    public void join() {
        for (var p : programmerThreads) {
            if (Thread.currentThread().isInterrupted()) {
                p.interrupt();
            }
            try {
                p.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        waiterService.shutdown();
    }

    public List<Integer> getFoodDistribution() {
        return programmers.stream().map(Programmer::getEatenFood).toList();
    }
}
