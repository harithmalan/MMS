package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.DailySummaryAsserts.*;
import static com.mycotech.backend.domain.DailySummaryTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DailySummaryMapperTest {

    private DailySummaryMapper dailySummaryMapper;

    @BeforeEach
    void setUp() {
        dailySummaryMapper = new DailySummaryMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDailySummarySample1();
        var actual = dailySummaryMapper.toEntity(dailySummaryMapper.toDto(expected));
        assertDailySummaryAllPropertiesEquals(expected, actual);
    }
}
