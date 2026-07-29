package com.mycotech.backend.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DailySummaryDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DailySummaryDTO.class);
        DailySummaryDTO dailySummaryDTO1 = new DailySummaryDTO();
        dailySummaryDTO1.setId(1L);
        DailySummaryDTO dailySummaryDTO2 = new DailySummaryDTO();
        assertThat(dailySummaryDTO1).isNotEqualTo(dailySummaryDTO2);
        dailySummaryDTO2.setId(dailySummaryDTO1.getId());
        assertThat(dailySummaryDTO1).isEqualTo(dailySummaryDTO2);
        dailySummaryDTO2.setId(2L);
        assertThat(dailySummaryDTO1).isNotEqualTo(dailySummaryDTO2);
        dailySummaryDTO1.setId(null);
        assertThat(dailySummaryDTO1).isNotEqualTo(dailySummaryDTO2);
    }
}
