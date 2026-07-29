package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.MushroomStrainAsserts.*;
import static com.mycotech.backend.domain.MushroomStrainTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MushroomStrainMapperTest {

    private MushroomStrainMapper mushroomStrainMapper;

    @BeforeEach
    void setUp() {
        mushroomStrainMapper = new MushroomStrainMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getMushroomStrainSample1();
        var actual = mushroomStrainMapper.toEntity(mushroomStrainMapper.toDto(expected));
        assertMushroomStrainAllPropertiesEquals(expected, actual);
    }
}
