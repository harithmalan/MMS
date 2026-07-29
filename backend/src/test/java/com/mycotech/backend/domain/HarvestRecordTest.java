package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.CultivationBatchTestSamples.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;
import static com.mycotech.backend.domain.HarvestRecordTestSamples.*;
import static com.mycotech.backend.domain.ProductTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class HarvestRecordTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(HarvestRecord.class);
        HarvestRecord harvestRecord1 = getHarvestRecordSample1();
        HarvestRecord harvestRecord2 = new HarvestRecord();
        assertThat(harvestRecord1).isNotEqualTo(harvestRecord2);

        harvestRecord2.setId(harvestRecord1.getId());
        assertThat(harvestRecord1).isEqualTo(harvestRecord2);

        harvestRecord2 = getHarvestRecordSample2();
        assertThat(harvestRecord1).isNotEqualTo(harvestRecord2);
    }

    @Test
    void farmTest() {
        HarvestRecord harvestRecord = getHarvestRecordRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        harvestRecord.setFarm(farmBack);
        assertThat(harvestRecord.getFarm()).isEqualTo(farmBack);

        harvestRecord.farm(null);
        assertThat(harvestRecord.getFarm()).isNull();
    }

    @Test
    void batchTest() {
        HarvestRecord harvestRecord = getHarvestRecordRandomSampleGenerator();
        CultivationBatch cultivationBatchBack = getCultivationBatchRandomSampleGenerator();

        harvestRecord.setBatch(cultivationBatchBack);
        assertThat(harvestRecord.getBatch()).isEqualTo(cultivationBatchBack);

        harvestRecord.batch(null);
        assertThat(harvestRecord.getBatch()).isNull();
    }

    @Test
    void productTest() {
        HarvestRecord harvestRecord = getHarvestRecordRandomSampleGenerator();
        Product productBack = getProductRandomSampleGenerator();

        harvestRecord.setProduct(productBack);
        assertThat(harvestRecord.getProduct()).isEqualTo(productBack);

        harvestRecord.product(null);
        assertThat(harvestRecord.getProduct()).isNull();
    }
}
