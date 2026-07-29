package com.mycotech.backend.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CultivationLogDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(CultivationLogDTO.class);
        CultivationLogDTO cultivationLogDTO1 = new CultivationLogDTO();
        cultivationLogDTO1.setId(1L);
        CultivationLogDTO cultivationLogDTO2 = new CultivationLogDTO();
        assertThat(cultivationLogDTO1).isNotEqualTo(cultivationLogDTO2);
        cultivationLogDTO2.setId(cultivationLogDTO1.getId());
        assertThat(cultivationLogDTO1).isEqualTo(cultivationLogDTO2);
        cultivationLogDTO2.setId(2L);
        assertThat(cultivationLogDTO1).isNotEqualTo(cultivationLogDTO2);
        cultivationLogDTO1.setId(null);
        assertThat(cultivationLogDTO1).isNotEqualTo(cultivationLogDTO2);
    }
}
