package org.labs;

import java.io.FileNotFoundException;
import java.io.PrintWriter;

public class Main {

    // SpoonService:
    //      OrderedSpoonService
    //      LimitedSpoonService
    // WaiterService:
    //      SimpleWaiterService
    //      PrioritizedWaiterService

    public static void main(String[] args) {
        PrintWriter fileOut;
        try {
            fileOut = new PrintWriter("results.txt");
        } catch (FileNotFoundException e) {
            System.err.println("Failed to create results.txt: " + e.getMessage());
            return;
        }

        fileOut.println("OrderedSpoonService + SimpleWaiterService");
        CafeConfig config = CafeConfig.builder()
            .programmersNumber(10)
            .waitersNumber(4)
            .totalFood(10000)
            .spoonCount(10)
            .minDiscussTimeInMillis(1)
            .maxDiscussTimeInMillis(5)
            .minEatTimeInMillis(5)
            .maxEatTimeInMillis(10)
            .build();
        test(
            fileOut,
            config,
            new OrderedSpoonService(config.getSpoonCount()),
            new SimpleWaiterService(config.getWaitersNumber(), config.getTotalFood())
        );


        fileOut.println("\nOrderedSpoonService + SimpleWaiterService (discuss time > eat time)");
        config = CafeConfig.builder()
            .programmersNumber(10)
            .waitersNumber(4)
            .totalFood(10000)
            .spoonCount(10)
            .minDiscussTimeInMillis(5)
            .maxDiscussTimeInMillis(10)
            .minEatTimeInMillis(1)
            .maxEatTimeInMillis(5)
            .build();
        test(
            fileOut,
            config,
            new OrderedSpoonService(config.getSpoonCount()),
            new SimpleWaiterService(config.getWaitersNumber(), config.getTotalFood())
        );

        fileOut.println("\nLimitedSpoonService + SimpleWaiterService");
        config = CafeConfig.builder()
            .programmersNumber(10)
            .waitersNumber(4)
            .totalFood(10000)
            .spoonCount(10)
            .minDiscussTimeInMillis(1)
            .maxDiscussTimeInMillis(5)
            .minEatTimeInMillis(5)
            .maxEatTimeInMillis(10)
            .build();
        test(
            fileOut,
            config,
            new LimitedSpoonService(config.getSpoonCount()),
            new SimpleWaiterService(config.getWaitersNumber(), config.getTotalFood())
        );

        fileOut.println("\nOrderedSpoonService + PrioritizedWaiterService (10%)");
        config = CafeConfig.builder()
            .programmersNumber(10)
            .waitersNumber(4)
            .totalFood(10000)
            .spoonCount(10)
            .minDiscussTimeInMillis(1)
            .maxDiscussTimeInMillis(5)
            .minEatTimeInMillis(5)
            .maxEatTimeInMillis(10)
            .deltaPercentage(10)
            .build();
        test(
            fileOut,
            config,
            new OrderedSpoonService(config.getSpoonCount()),
            new PrioritizedWaiterService(config.getProgrammersNumber(), config.getWaitersNumber(), config.getTotalFood(), config.getDeltaPercentage())
        );

        fileOut.println("\nOrderedSpoonService + PrioritizedWaiterService (1%)");
        System.out.println("OrderedSpoonService + PrioritizedWaiterService (1%)");
        config = CafeConfig.builder()
            .programmersNumber(10)
            .waitersNumber(4)
            .totalFood(10000)
            .spoonCount(10)
            .minDiscussTimeInMillis(1)
            .maxDiscussTimeInMillis(5)
            .minEatTimeInMillis(5)
            .maxEatTimeInMillis(10)
            .deltaPercentage(1)
            .build();
        test(
            fileOut,
            config,
            new OrderedSpoonService(config.getSpoonCount()),
            new PrioritizedWaiterService(config.getProgrammersNumber(), config.getWaitersNumber(), config.getTotalFood(), config.getDeltaPercentage())
        );

        fileOut.println("\nLimitedSpoonService + PrioritizedWaiterService (1%)");
        config = CafeConfig.builder()
            .programmersNumber(10)
            .waitersNumber(4)
            .totalFood(10000)
            .spoonCount(10)
            .minDiscussTimeInMillis(1)
            .maxDiscussTimeInMillis(5)
            .minEatTimeInMillis(5)
            .maxEatTimeInMillis(10)
            .deltaPercentage(1)
            .build();
        test(
            fileOut,
            config,
            new LimitedSpoonService(config.getSpoonCount()),
            new PrioritizedWaiterService(config.getProgrammersNumber(), config.getWaitersNumber(), config.getTotalFood(), config.getDeltaPercentage())
        );

        fileOut.close();
    }

    private static void test(
        PrintWriter fileOut,
        CafeConfig config,
        SpoonService spoonService,
        WaiterService waiterService
    ) {
        Cafe cafe = new Cafe(config, waiterService, spoonService);

        long startTime = System.currentTimeMillis();

        cafe.start();
        cafe.join();

        long endTime = System.currentTimeMillis();

        long totalTime = endTime - startTime;

        var distribution = cafe.getFoodDistribution();
        var sum = distribution.stream().mapToInt(Integer::intValue).sum();
        var percentage = distribution.stream().map(value -> 100.0 * value / sum).toList();
        var minFood = distribution.stream().min(Integer::compare).get();
        var maxFood = distribution.stream().max(Integer::compare).get();
        var delta = 100.0 * (maxFood - minFood) / minFood;

        fileOut.println("Total time: " + totalTime + " ms");
        fileOut.printf("Delta: %.2f", delta);
        fileOut.println("%");
        fileOut.println(percentage);
        fileOut.flush();
    }
}
