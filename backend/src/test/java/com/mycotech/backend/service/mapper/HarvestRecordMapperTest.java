package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.HarvestRecordAsserts.*;
import static com.mycotech.backend.domain.HarvestRecordTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HarvestRecordMapperTest {

    private HarvestRecordMapper harvestRecordMapper;

    @BeforeEach
    void setUp() {
        harvestRecordMapper = new HarvestRecordMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getHarvestRecordSample1();
        var actual = harvestRecordMapper.toEntity(harvestRecordMapper.toDto(expected));
        assertHarvestRecordAllPropertiesEquals(expected, actual);
    }
}
