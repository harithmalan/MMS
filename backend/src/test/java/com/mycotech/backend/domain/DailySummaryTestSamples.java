package com.mycotech.backend.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class DailySummaryTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static DailySummary getDailySummarySample1() {
        return new DailySummary().id(1L).activeBatchCount(1).openIssueCount(1).completedTaskCount(1).lowStockItemCount(1);
    }

    public static DailySummary getDailySummarySample2() {
        return new DailySummary().id(2L).activeBatchCount(2).openIssueCount(2).completedTaskCount(2).lowStockItemCount(2);
    }

    public static DailySummary getDailySummaryRandomSampleGenerator() {
        return new DailySummary()
            .id(longCount.incrementAndGet())
            .activeBatchCount(intCount.incrementAndGet())
            .openIssueCount(intCount.incrementAndGet())
            .completedTaskCount(intCount.incrementAndGet())
            .lowStockItemCount(intCount.incrementAndGet());
    }
}
