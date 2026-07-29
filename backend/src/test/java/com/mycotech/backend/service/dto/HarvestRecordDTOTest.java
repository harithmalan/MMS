package com.mycotech.backend.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class HarvestRecordDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(HarvestRecordDTO.class);
        HarvestRecordDTO harvestRecordDTO1 = new HarvestRecordDTO();
        harvestRecordDTO1.setId(1L);
        HarvestRecordDTO harvestRecordDTO2 = new HarvestRecordDTO();
        assertThat(harvestRecordDTO1).isNotEqualTo(harvestRecordDTO2);
        harvestRecordDTO2.setId(harvestRecordDTO1.getId());
        assertThat(harvestRecordDTO1).isEqualTo(harvestRecordDTO2);
        harvestRecordDTO2.setId(2L);
        assertThat(harvestRecordDTO1).isNotEqualTo(harvestRecordDTO2);
        harvestRecordDTO1.setId(null);
        assertThat(harvestRecordDTO1).isNotEqualTo(harvestRecordDTO2);
    }
}
