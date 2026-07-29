package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.FarmTaskAsserts.*;
import static com.mycotech.backend.domain.FarmTaskTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FarmTaskMapperTest {

    private FarmTaskMapper farmTaskMapper;

    @BeforeEach
    void setUp() {
        farmTaskMapper = new FarmTaskMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getFarmTaskSample1();
        var actual = farmTaskMapper.toEntity(farmTaskMapper.toDto(expected));
        assertFarmTaskAllPropertiesEquals(expected, actual);
    }
}
