package com.mycotech.backend.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DistributionTripDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DistributionTripDTO.class);
        DistributionTripDTO distributionTripDTO1 = new DistributionTripDTO();
        distributionTripDTO1.setId(1L);
        DistributionTripDTO distributionTripDTO2 = new DistributionTripDTO();
        assertThat(distributionTripDTO1).isNotEqualTo(distributionTripDTO2);
        distributionTripDTO2.setId(distributionTripDTO1.getId());
        assertThat(distributionTripDTO1).isEqualTo(distributionTripDTO2);
        distributionTripDTO2.setId(2L);
        assertThat(distributionTripDTO1).isNotEqualTo(distributionTripDTO2);
        distributionTripDTO1.setId(null);
        assertThat(distributionTripDTO1).isNotEqualTo(distributionTripDTO2);
    }
}
