package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.DailySummaryTestSamples.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DailySummaryTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DailySummary.class);
        DailySummary dailySummary1 = getDailySummarySample1();
        DailySummary dailySummary2 = new DailySummary();
        assertThat(dailySummary1).isNotEqualTo(dailySummary2);

        dailySummary2.setId(dailySummary1.getId());
        assertThat(dailySummary1).isEqualTo(dailySummary2);

        dailySummary2 = getDailySummarySample2();
        assertThat(dailySummary1).isNotEqualTo(dailySummary2);
    }

    @Test
    void farmTest() {
        DailySummary dailySummary = getDailySummaryRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        dailySummary.setFarm(farmBack);
        assertThat(dailySummary.getFarm()).isEqualTo(farmBack);

        dailySummary.farm(null);
        assertThat(dailySummary.getFarm()).isNull();
    }
}
