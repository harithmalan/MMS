package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.InventoryItemAsserts.*;
import static com.mycotech.backend.domain.InventoryItemTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InventoryItemMapperTest {

    private InventoryItemMapper inventoryItemMapper;

    @BeforeEach
    void setUp() {
        inventoryItemMapper = new InventoryItemMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getInventoryItemSample1();
        var actual = inventoryItemMapper.toEntity(inventoryItemMapper.toDto(expected));
        assertInventoryItemAllPropertiesEquals(expected, actual);
    }
}
