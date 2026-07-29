package com.mycotech.backend.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class MushroomStrainTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static MushroomStrain getMushroomStrainSample1() {
        return new MushroomStrain()
            .id(1L)
            .name("name1")
            .species("species1")
            .supplierName("supplierName1")
            .idealSubstrate("idealSubstrate1")
            .expectedIncubationDays(1)
            .expectedFruitingDays(1);
    }

    public static MushroomStrain getMushroomStrainSample2() {
        return new MushroomStrain()
            .id(2L)
            .name("name2")
            .species("species2")
            .supplierName("supplierName2")
            .idealSubstrate("idealSubstrate2")
            .expectedIncubationDays(2)
            .expectedFruitingDays(2);
    }

    public static MushroomStrain getMushroomStrainRandomSampleGenerator() {
        return new MushroomStrain()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .species(UUID.randomUUID().toString())
            .supplierName(UUID.randomUUID().toString())
            .idealSubstrate(UUID.randomUUID().toString())
            .expectedIncubationDays(intCount.incrementAndGet())
            .expectedFruitingDays(intCount.incrementAndGet());
    }
}
