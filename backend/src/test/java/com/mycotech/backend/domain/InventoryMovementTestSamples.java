package com.mycotech.backend.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class InventoryMovementTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static InventoryMovement getInventoryMovementSample1() {
        return new InventoryMovement().id(1L).reason("reason1");
    }

    public static InventoryMovement getInventoryMovementSample2() {
        return new InventoryMovement().id(2L).reason("reason2");
    }

    public static InventoryMovement getInventoryMovementRandomSampleGenerator() {
        return new InventoryMovement().id(longCount.incrementAndGet()).reason(UUID.randomUUID().toString());
    }
}
