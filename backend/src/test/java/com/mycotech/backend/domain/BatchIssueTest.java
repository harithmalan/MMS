package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.BatchIssueTestSamples.*;
import static com.mycotech.backend.domain.CultivationBatchTestSamples.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;
import static com.mycotech.backend.domain.GrowingRoomTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class BatchIssueTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(BatchIssue.class);
        BatchIssue batchIssue1 = getBatchIssueSample1();
        BatchIssue batchIssue2 = new BatchIssue();
        assertThat(batchIssue1).isNotEqualTo(batchIssue2);

        batchIssue2.setId(batchIssue1.getId());
        assertThat(batchIssue1).isEqualTo(batchIssue2);

        batchIssue2 = getBatchIssueSample2();
        assertThat(batchIssue1).isNotEqualTo(batchIssue2);
    }

    @Test
    void farmTest() {
        BatchIssue batchIssue = getBatchIssueRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        batchIssue.setFarm(farmBack);
        assertThat(batchIssue.getFarm()).isEqualTo(farmBack);

        batchIssue.farm(null);
        assertThat(batchIssue.getFarm()).isNull();
    }

    @Test
    void batchTest() {
        BatchIssue batchIssue = getBatchIssueRandomSampleGenerator();
        CultivationBatch cultivationBatchBack = getCultivationBatchRandomSampleGenerator();

        batchIssue.setBatch(cultivationBatchBack);
        assertThat(batchIssue.getBatch()).isEqualTo(cultivationBatchBack);

        batchIssue.batch(null);
        assertThat(batchIssue.getBatch()).isNull();
    }

    @Test
    void roomTest() {
        BatchIssue batchIssue = getBatchIssueRandomSampleGenerator();
        GrowingRoom growingRoomBack = getGrowingRoomRandomSampleGenerator();

        batchIssue.setRoom(growingRoomBack);
        assertThat(batchIssue.getRoom()).isEqualTo(growingRoomBack);

        batchIssue.room(null);
        assertThat(batchIssue.getRoom()).isNull();
    }
}
