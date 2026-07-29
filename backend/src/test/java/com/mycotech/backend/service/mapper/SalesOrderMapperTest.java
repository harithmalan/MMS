package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.SalesOrderAsserts.*;
import static com.mycotech.backend.domain.SalesOrderTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SalesOrderMapperTest {

    private SalesOrderMapper salesOrderMapper;

    @BeforeEach
    void setUp() {
        salesOrderMapper = new SalesOrderMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getSalesOrderSample1();
        var actual = salesOrderMapper.toEntity(salesOrderMapper.toDto(expected));
        assertSalesOrderAllPropertiesEquals(expected, actual);
    }
}
