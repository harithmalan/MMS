package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.InventoryMovementAsserts.*;
import static com.mycotech.backend.domain.InventoryMovementTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InventoryMovementMapperTest {

    private InventoryMovementMapper inventoryMovementMapper;

    @BeforeEach
    void setUp() {
        inventoryMovementMapper = new InventoryMovementMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getInventoryMovementSample1();
        var actual = inventoryMovementMapper.toEntity(inventoryMovementMapper.toDto(expected));
        assertInventoryMovementAllPropertiesEquals(expected, actual);
    }
}
