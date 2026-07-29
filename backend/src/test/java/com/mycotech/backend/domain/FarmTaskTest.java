package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.CultivationBatchTestSamples.*;
import static com.mycotech.backend.domain.FarmTaskTestSamples.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;
import static com.mycotech.backend.domain.GrowingRoomTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class FarmTaskTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(FarmTask.class);
        FarmTask farmTask1 = getFarmTaskSample1();
        FarmTask farmTask2 = new FarmTask();
        assertThat(farmTask1).isNotEqualTo(farmTask2);

        farmTask2.setId(farmTask1.getId());
        assertThat(farmTask1).isEqualTo(farmTask2);

        farmTask2 = getFarmTaskSample2();
        assertThat(farmTask1).isNotEqualTo(farmTask2);
    }

    @Test
    void farmTest() {
        FarmTask farmTask = getFarmTaskRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        farmTask.setFarm(farmBack);
        assertThat(farmTask.getFarm()).isEqualTo(farmBack);

        farmTask.farm(null);
        assertThat(farmTask.getFarm()).isNull();
    }

    @Test
    void roomTest() {
        FarmTask farmTask = getFarmTaskRandomSampleGenerator();
        GrowingRoom growingRoomBack = getGrowingRoomRandomSampleGenerator();

        farmTask.setRoom(growingRoomBack);
        assertThat(farmTask.getRoom()).isEqualTo(growingRoomBack);

        farmTask.room(null);
        assertThat(farmTask.getRoom()).isNull();
    }

    @Test
    void batchTest() {
        FarmTask farmTask = getFarmTaskRandomSampleGenerator();
        CultivationBatch cultivationBatchBack = getCultivationBatchRandomSampleGenerator();

        farmTask.setBatch(cultivationBatchBack);
        assertThat(farmTask.getBatch()).isEqualTo(cultivationBatchBack);

        farmTask.batch(null);
        assertThat(farmTask.getBatch()).isNull();
    }
}
