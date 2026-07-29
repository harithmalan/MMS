package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.DeliveryStopAsserts.*;
import static com.mycotech.backend.domain.DeliveryStopTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DeliveryStopMapperTest {

    private DeliveryStopMapper deliveryStopMapper;

    @BeforeEach
    void setUp() {
        deliveryStopMapper = new DeliveryStopMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDeliveryStopSample1();
        var actual = deliveryStopMapper.toEntity(deliveryStopMapper.toDto(expected));
        assertDeliveryStopAllPropertiesEquals(expected, actual);
    }
}
