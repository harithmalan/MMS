package com.mycotech.backend.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class FarmTaskDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(FarmTaskDTO.class);
        FarmTaskDTO farmTaskDTO1 = new FarmTaskDTO();
        farmTaskDTO1.setId(1L);
        FarmTaskDTO farmTaskDTO2 = new FarmTaskDTO();
        assertThat(farmTaskDTO1).isNotEqualTo(farmTaskDTO2);
        farmTaskDTO2.setId(farmTaskDTO1.getId());
        assertThat(farmTaskDTO1).isEqualTo(farmTaskDTO2);
        farmTaskDTO2.setId(2L);
        assertThat(farmTaskDTO1).isNotEqualTo(farmTaskDTO2);
        farmTaskDTO1.setId(null);
        assertThat(farmTaskDTO1).isNotEqualTo(farmTaskDTO2);
    }
}
