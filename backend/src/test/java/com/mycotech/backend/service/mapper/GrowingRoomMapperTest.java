package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.GrowingRoomAsserts.*;
import static com.mycotech.backend.domain.GrowingRoomTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GrowingRoomMapperTest {

    private GrowingRoomMapper growingRoomMapper;

    @BeforeEach
    void setUp() {
        growingRoomMapper = new GrowingRoomMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getGrowingRoomSample1();
        var actual = growingRoomMapper.toEntity(growingRoomMapper.toDto(expected));
        assertGrowingRoomAllPropertiesEquals(expected, actual);
    }
}
