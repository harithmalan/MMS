package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.DemandRecordTestSamples.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;
import static com.mycotech.backend.domain.ProductTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DemandRecordTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DemandRecord.class);
        DemandRecord demandRecord1 = getDemandRecordSample1();
        DemandRecord demandRecord2 = new DemandRecord();
        assertThat(demandRecord1).isNotEqualTo(demandRecord2);

        demandRecord2.setId(demandRecord1.getId());
        assertThat(demandRecord1).isEqualTo(demandRecord2);

        demandRecord2 = getDemandRecordSample2();
        assertThat(demandRecord1).isNotEqualTo(demandRecord2);
    }

    @Test
    void farmTest() {
        DemandRecord demandRecord = getDemandRecordRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        demandRecord.setFarm(farmBack);
        assertThat(demandRecord.getFarm()).isEqualTo(farmBack);

        demandRecord.farm(null);
        assertThat(demandRecord.getFarm()).isNull();
    }

    @Test
    void productTest() {
        DemandRecord demandRecord = getDemandRecordRandomSampleGenerator();
        Product productBack = getProductRandomSampleGenerator();

        demandRecord.setProduct(productBack);
        assertThat(demandRecord.getProduct()).isEqualTo(productBack);

        demandRecord.product(null);
        assertThat(demandRecord.getProduct()).isNull();
    }
}
