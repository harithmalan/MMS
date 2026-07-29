package com.mycotech.backend.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class DatasetFileTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static DatasetFile getDatasetFileSample1() {
        return new DatasetFile().id(1L).fileName("fileName1").storagePath("storagePath1").contentType("contentType1").rowCount(1L);
    }

    public static DatasetFile getDatasetFileSample2() {
        return new DatasetFile().id(2L).fileName("fileName2").storagePath("storagePath2").contentType("contentType2").rowCount(2L);
    }

    public static DatasetFile getDatasetFileRandomSampleGenerator() {
        return new DatasetFile()
            .id(longCount.incrementAndGet())
            .fileName(UUID.randomUUID().toString())
            .storagePath(UUID.randomUUID().toString())
            .contentType(UUID.randomUUID().toString())
            .rowCount(longCount.incrementAndGet());
    }
}
