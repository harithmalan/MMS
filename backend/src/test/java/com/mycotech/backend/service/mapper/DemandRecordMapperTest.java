package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.DemandRecordAsserts.*;
import static com.mycotech.backend.domain.DemandRecordTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DemandRecordMapperTest {

    private DemandRecordMapper demandRecordMapper;

    @BeforeEach
    void setUp() {
        demandRecordMapper = new DemandRecordMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDemandRecordSample1();
        var actual = demandRecordMapper.toEntity(demandRecordMapper.toDto(expected));
        assertDemandRecordAllPropertiesEquals(expected, actual);
    }
}
