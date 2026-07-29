package com.mycotech.backend.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class BatchIssueTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static BatchIssue getBatchIssueSample1() {
        return new BatchIssue().id(1L).title("title1").issueType("issueType1").imageUrl("imageUrl1");
    }

    public static BatchIssue getBatchIssueSample2() {
        return new BatchIssue().id(2L).title("title2").issueType("issueType2").imageUrl("imageUrl2");
    }

    public static BatchIssue getBatchIssueRandomSampleGenerator() {
        return new BatchIssue()
            .id(longCount.incrementAndGet())
            .title(UUID.randomUUID().toString())
            .issueType(UUID.randomUUID().toString())
            .imageUrl(UUID.randomUUID().toString());
    }
}
