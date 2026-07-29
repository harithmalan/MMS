package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.FarmAsserts.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FarmMapperTest {

    private FarmMapper farmMapper;

    @BeforeEach
    void setUp() {
        farmMapper = new FarmMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getFarmSample1();
        var actual = farmMapper.toEntity(farmMapper.toDto(expected));
        assertFarmAllPropertiesEquals(expected, actual);
    }
}
