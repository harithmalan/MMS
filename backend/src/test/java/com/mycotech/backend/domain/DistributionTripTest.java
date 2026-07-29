package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.DistributionTripTestSamples.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DistributionTripTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DistributionTrip.class);
        DistributionTrip distributionTrip1 = getDistributionTripSample1();
        DistributionTrip distributionTrip2 = new DistributionTrip();
        assertThat(distributionTrip1).isNotEqualTo(distributionTrip2);

        distributionTrip2.setId(distributionTrip1.getId());
        assertThat(distributionTrip1).isEqualTo(distributionTrip2);

        distributionTrip2 = getDistributionTripSample2();
        assertThat(distributionTrip1).isNotEqualTo(distributionTrip2);
    }

    @Test
    void farmTest() {
        DistributionTrip distributionTrip = getDistributionTripRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        distributionTrip.setFarm(farmBack);
        assertThat(distributionTrip.getFarm()).isEqualTo(farmBack);

        distributionTrip.farm(null);
        assertThat(distributionTrip.getFarm()).isNull();
    }
}
