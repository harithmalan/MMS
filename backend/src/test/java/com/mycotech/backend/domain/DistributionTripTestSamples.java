package com.mycotech.backend.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class DistributionTripTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static DistributionTrip getDistributionTripSample1() {
        return new DistributionTrip()
            .id(1L)
            .tripCode("tripCode1")
            .routeName("routeName1")
            .vehicleNumber("vehicleNumber1")
            .driverName("driverName1");
    }

    public static DistributionTrip getDistributionTripSample2() {
        return new DistributionTrip()
            .id(2L)
            .tripCode("tripCode2")
            .routeName("routeName2")
            .vehicleNumber("vehicleNumber2")
            .driverName("driverName2");
    }

    public static DistributionTrip getDistributionTripRandomSampleGenerator() {
        return new DistributionTrip()
            .id(longCount.incrementAndGet())
            .tripCode(UUID.randomUUID().toString())
            .routeName(UUID.randomUUID().toString())
            .vehicleNumber(UUID.randomUUID().toString())
            .driverName(UUID.randomUUID().toString());
    }
}
