package com.mycotech.backend.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class InventoryItemTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static InventoryItem getInventoryItemSample1() {
        return new InventoryItem().id(1L).name("name1").sku("sku1").unit("unit1").storageLocation("storageLocation1");
    }

    public static InventoryItem getInventoryItemSample2() {
        return new InventoryItem().id(2L).name("name2").sku("sku2").unit("unit2").storageLocation("storageLocation2");
    }

    public static InventoryItem getInventoryItemRandomSampleGenerator() {
        return new InventoryItem()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .sku(UUID.randomUUID().toString())
            .unit(UUID.randomUUID().toString())
            .storageLocation(UUID.randomUUID().toString());
    }
}
