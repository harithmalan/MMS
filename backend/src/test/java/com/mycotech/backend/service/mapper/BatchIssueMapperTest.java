package com.mycotech.backend.service.mapper;

import static com.mycotech.backend.domain.BatchIssueAsserts.*;
import static com.mycotech.backend.domain.BatchIssueTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BatchIssueMapperTest {

    private BatchIssueMapper batchIssueMapper;

    @BeforeEach
    void setUp() {
        batchIssueMapper = new BatchIssueMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getBatchIssueSample1();
        var actual = batchIssueMapper.toEntity(batchIssueMapper.toDto(expected));
        assertBatchIssueAllPropertiesEquals(expected, actual);
    }
}
