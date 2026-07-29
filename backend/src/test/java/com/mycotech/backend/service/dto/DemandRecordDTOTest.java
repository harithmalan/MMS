package com.mycotech.backend.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DemandRecordDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DemandRecordDTO.class);
        DemandRecordDTO demandRecordDTO1 = new DemandRecordDTO();
        demandRecordDTO1.setId(1L);
        DemandRecordDTO demandRecordDTO2 = new DemandRecordDTO();
        assertThat(demandRecordDTO1).isNotEqualTo(demandRecordDTO2);
        demandRecordDTO2.setId(demandRecordDTO1.getId());
        assertThat(demandRecordDTO1).isEqualTo(demandRecordDTO2);
        demandRecordDTO2.setId(2L);
        assertThat(demandRecordDTO1).isNotEqualTo(demandRecordDTO2);
        demandRecordDTO1.setId(null);
        assertThat(demandRecordDTO1).isNotEqualTo(demandRecordDTO2);
    }
}
