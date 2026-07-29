package com.mycotech.backend.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ScanEventDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ScanEventDTO.class);
        ScanEventDTO scanEventDTO1 = new ScanEventDTO();
        scanEventDTO1.setId(1L);
        ScanEventDTO scanEventDTO2 = new ScanEventDTO();
        assertThat(scanEventDTO1).isNotEqualTo(scanEventDTO2);
        scanEventDTO2.setId(scanEventDTO1.getId());
        assertThat(scanEventDTO1).isEqualTo(scanEventDTO2);
        scanEventDTO2.setId(2L);
        assertThat(scanEventDTO1).isNotEqualTo(scanEventDTO2);
        scanEventDTO1.setId(null);
        assertThat(scanEventDTO1).isNotEqualTo(scanEventDTO2);
    }
}
