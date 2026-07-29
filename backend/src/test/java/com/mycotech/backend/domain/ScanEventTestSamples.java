package com.mycotech.backend.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ScanEventTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static ScanEvent getScanEventSample1() {
        return new ScanEvent().id(1L).targetCode("targetCode1").resultMessage("resultMessage1").imageUrl("imageUrl1");
    }

    public static ScanEvent getScanEventSample2() {
        return new ScanEvent().id(2L).targetCode("targetCode2").resultMessage("resultMessage2").imageUrl("imageUrl2");
    }

    public static ScanEvent getScanEventRandomSampleGenerator() {
        return new ScanEvent()
            .id(longCount.incrementAndGet())
            .targetCode(UUID.randomUUID().toString())
            .resultMessage(UUID.randomUUID().toString())
            .imageUrl(UUID.randomUUID().toString());
    }
}
