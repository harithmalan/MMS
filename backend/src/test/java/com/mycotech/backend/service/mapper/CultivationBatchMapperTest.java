package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.CultivationBatchAsserts.*;
import static com.mycotech.backend.domain.CultivationBatchTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CultivationBatchMapperTest {

    private CultivationBatchMapper cultivationBatchMapper;

    @BeforeEach
    void setUp() {
        cultivationBatchMapper = new CultivationBatchMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getCultivationBatchSample1();
        var actual = cultivationBatchMapper.toEntity(cultivationBatchMapper.toDto(expected));
        assertCultivationBatchAllPropertiesEquals(expected, actual);
    }
}
