package com.mycotech.backend.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CultivationBatchDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(CultivationBatchDTO.class);
        CultivationBatchDTO cultivationBatchDTO1 = new CultivationBatchDTO();
        cultivationBatchDTO1.setId(1L);
        CultivationBatchDTO cultivationBatchDTO2 = new CultivationBatchDTO();
        assertThat(cultivationBatchDTO1).isNotEqualTo(cultivationBatchDTO2);
        cultivationBatchDTO2.setId(cultivationBatchDTO1.getId());
        assertThat(cultivationBatchDTO1).isEqualTo(cultivationBatchDTO2);
        cultivationBatchDTO2.setId(2L);
        assertThat(cultivationBatchDTO1).isNotEqualTo(cultivationBatchDTO2);
        cultivationBatchDTO1.setId(null);
        assertThat(cultivationBatchDTO1).isNotEqualTo(cultivationBatchDTO2);
    }
}
