package com.mycotech.backend.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class FarmMemberDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(FarmMemberDTO.class);
        FarmMemberDTO farmMemberDTO1 = new FarmMemberDTO();
        farmMemberDTO1.setId(1L);
        FarmMemberDTO farmMemberDTO2 = new FarmMemberDTO();
        assertThat(farmMemberDTO1).isNotEqualTo(farmMemberDTO2);
        farmMemberDTO2.setId(farmMemberDTO1.getId());
        assertThat(farmMemberDTO1).isEqualTo(farmMemberDTO2);
        farmMemberDTO2.setId(2L);
        assertThat(farmMemberDTO1).isNotEqualTo(farmMemberDTO2);
        farmMemberDTO1.setId(null);
        assertThat(farmMemberDTO1).isNotEqualTo(farmMemberDTO2);
    }
}
