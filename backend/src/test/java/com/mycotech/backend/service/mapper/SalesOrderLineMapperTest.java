package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.SalesOrderLineAsserts.*;
import static com.mycotech.backend.domain.SalesOrderLineTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SalesOrderLineMapperTest {

    private SalesOrderLineMapper salesOrderLineMapper;

    @BeforeEach
    void setUp() {
        salesOrderLineMapper = new SalesOrderLineMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getSalesOrderLineSample1();
        var actual = salesOrderLineMapper.toEntity(salesOrderLineMapper.toDto(expected));
        assertSalesOrderLineAllPropertiesEquals(expected, actual);
    }
}
