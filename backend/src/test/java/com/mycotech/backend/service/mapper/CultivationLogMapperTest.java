package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.CultivationLogAsserts.*;
import static com.mycotech.backend.domain.CultivationLogTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CultivationLogMapperTest {

    private CultivationLogMapper cultivationLogMapper;

    @BeforeEach
    void setUp() {
        cultivationLogMapper = new CultivationLogMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getCultivationLogSample1();
        var actual = cultivationLogMapper.toEntity(cultivationLogMapper.toDto(expected));
        assertCultivationLogAllPropertiesEquals(expected, actual);
    }
}
