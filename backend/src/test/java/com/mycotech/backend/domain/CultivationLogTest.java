package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.CultivationBatchTestSamples.*;
import static com.mycotech.backend.domain.CultivationLogTestSamples.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;
import static com.mycotech.backend.domain.GrowingRoomTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CultivationLogTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(CultivationLog.class);
        CultivationLog cultivationLog1 = getCultivationLogSample1();
        CultivationLog cultivationLog2 = new CultivationLog();
        assertThat(cultivationLog1).isNotEqualTo(cultivationLog2);

        cultivationLog2.setId(cultivationLog1.getId());
        assertThat(cultivationLog1).isEqualTo(cultivationLog2);

        cultivationLog2 = getCultivationLogSample2();
        assertThat(cultivationLog1).isNotEqualTo(cultivationLog2);
    }

    @Test
    void farmTest() {
        CultivationLog cultivationLog = getCultivationLogRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        cultivationLog.setFarm(farmBack);
        assertThat(cultivationLog.getFarm()).isEqualTo(farmBack);

        cultivationLog.farm(null);
        assertThat(cultivationLog.getFarm()).isNull();
    }

    @Test
    void batchTest() {
        CultivationLog cultivationLog = getCultivationLogRandomSampleGenerator();
        CultivationBatch cultivationBatchBack = getCultivationBatchRandomSampleGenerator();

        cultivationLog.setBatch(cultivationBatchBack);
        assertThat(cultivationLog.getBatch()).isEqualTo(cultivationBatchBack);

        cultivationLog.batch(null);
        assertThat(cultivationLog.getBatch()).isNull();
    }

    @Test
    void roomTest() {
        CultivationLog cultivationLog = getCultivationLogRandomSampleGenerator();
        GrowingRoom growingRoomBack = getGrowingRoomRandomSampleGenerator();

        cultivationLog.setRoom(growingRoomBack);
        assertThat(cultivationLog.getRoom()).isEqualTo(growingRoomBack);

        cultivationLog.room(null);
        assertThat(cultivationLog.getRoom()).isNull();
    }
}
