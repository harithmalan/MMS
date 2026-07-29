package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.ScanEventAsserts.*;
import static com.mycotech.backend.domain.ScanEventTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ScanEventMapperTest {

    private ScanEventMapper scanEventMapper;

    @BeforeEach
    void setUp() {
        scanEventMapper = new ScanEventMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getScanEventSample1();
        var actual = scanEventMapper.toEntity(scanEventMapper.toDto(expected));
        assertScanEventAllPropertiesEquals(expected, actual);
    }
}
