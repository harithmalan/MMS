package com.mycotech.backend.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class GrowingRoomDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(GrowingRoomDTO.class);
        GrowingRoomDTO growingRoomDTO1 = new GrowingRoomDTO();
        growingRoomDTO1.setId(1L);
        GrowingRoomDTO growingRoomDTO2 = new GrowingRoomDTO();
        assertThat(growingRoomDTO1).isNotEqualTo(growingRoomDTO2);
        growingRoomDTO2.setId(growingRoomDTO1.getId());
        assertThat(growingRoomDTO1).isEqualTo(growingRoomDTO2);
        growingRoomDTO2.setId(2L);
        assertThat(growingRoomDTO1).isNotEqualTo(growingRoomDTO2);
        growingRoomDTO1.setId(null);
        assertThat(growingRoomDTO1).isNotEqualTo(growingRoomDTO2);
    }
}
