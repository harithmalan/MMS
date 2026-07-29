package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.DistributionTripAsserts.*;
import static com.mycotech.backend.domain.DistributionTripTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DistributionTripMapperTest {

    private DistributionTripMapper distributionTripMapper;

    @BeforeEach
    void setUp() {
        distributionTripMapper = new DistributionTripMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDistributionTripSample1();
        var actual = distributionTripMapper.toEntity(distributionTripMapper.toDto(expected));
        assertDistributionTripAllPropertiesEquals(expected, actual);
    }
}
