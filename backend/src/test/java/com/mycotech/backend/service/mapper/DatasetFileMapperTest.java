package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.DatasetFileAsserts.*;
import static com.mycotech.backend.domain.DatasetFileTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DatasetFileMapperTest {

    private DatasetFileMapper datasetFileMapper;

    @BeforeEach
    void setUp() {
        datasetFileMapper = new DatasetFileMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDatasetFileSample1();
        var actual = datasetFileMapper.toEntity(datasetFileMapper.toDto(expected));
        assertDatasetFileAllPropertiesEquals(expected, actual);
    }
}
