package org.labs;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CafeConfig {
    private final int programmersNumber;
    private final int waitersNumber;
    private final int totalFood;
    private final int spoonCount;
    @Builder.Default
    private final int minDiscussTimeInMillis = 1;
    @Builder.Default
    private final int maxDiscussTimeInMillis = 5;
    @Builder.Default
    private final int minEatTimeInMillis = 5;
    @Builder.Default
    private final int maxEatTimeInMillis = 10;
    private final Integer deltaPercentage; // Optional, for PrioritizedWaiterService
}

