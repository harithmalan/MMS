package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.FarmMemberAsserts.*;
import static com.mycotech.backend.domain.FarmMemberTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FarmMemberMapperTest {

    private FarmMemberMapper farmMemberMapper;

    @BeforeEach
    void setUp() {
        farmMemberMapper = new FarmMemberMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getFarmMemberSample1();
        var actual = farmMemberMapper.toEntity(farmMemberMapper.toDto(expected));
        assertFarmMemberAllPropertiesEquals(expected, actual);
    }
}
