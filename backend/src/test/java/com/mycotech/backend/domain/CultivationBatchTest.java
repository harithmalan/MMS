package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.CultivationBatchTestSamples.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;
import static com.mycotech.backend.domain.GrowingRoomTestSamples.*;
import static com.mycotech.backend.domain.MushroomStrainTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CultivationBatchTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(CultivationBatch.class);
        CultivationBatch cultivationBatch1 = getCultivationBatchSample1();
        CultivationBatch cultivationBatch2 = new CultivationBatch();
        assertThat(cultivationBatch1).isNotEqualTo(cultivationBatch2);

        cultivationBatch2.setId(cultivationBatch1.getId());
        assertThat(cultivationBatch1).isEqualTo(cultivationBatch2);

        cultivationBatch2 = getCultivationBatchSample2();
        assertThat(cultivationBatch1).isNotEqualTo(cultivationBatch2);
    }

    @Test
    void farmTest() {
        CultivationBatch cultivationBatch = getCultivationBatchRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        cultivationBatch.setFarm(farmBack);
        assertThat(cultivationBatch.getFarm()).isEqualTo(farmBack);

        cultivationBatch.farm(null);
        assertThat(cultivationBatch.getFarm()).isNull();
    }

    @Test
    void roomTest() {
        CultivationBatch cultivationBatch = getCultivationBatchRandomSampleGenerator();
        GrowingRoom growingRoomBack = getGrowingRoomRandomSampleGenerator();

        cultivationBatch.setRoom(growingRoomBack);
        assertThat(cultivationBatch.getRoom()).isEqualTo(growingRoomBack);

        cultivationBatch.room(null);
        assertThat(cultivationBatch.getRoom()).isNull();
    }

    @Test
    void strainTest() {
        CultivationBatch cultivationBatch = getCultivationBatchRandomSampleGenerator();
        MushroomStrain mushroomStrainBack = getMushroomStrainRandomSampleGenerator();

        cultivationBatch.setStrain(mushroomStrainBack);
        assertThat(cultivationBatch.getStrain()).isEqualTo(mushroomStrainBack);

        cultivationBatch.strain(null);
        assertThat(cultivationBatch.getStrain()).isNull();
    }
}
