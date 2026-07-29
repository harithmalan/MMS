package com.mycotech.backend.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DeliveryStopDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DeliveryStopDTO.class);
        DeliveryStopDTO deliveryStopDTO1 = new DeliveryStopDTO();
        deliveryStopDTO1.setId(1L);
        DeliveryStopDTO deliveryStopDTO2 = new DeliveryStopDTO();
        assertThat(deliveryStopDTO1).isNotEqualTo(deliveryStopDTO2);
        deliveryStopDTO2.setId(deliveryStopDTO1.getId());
        assertThat(deliveryStopDTO1).isEqualTo(deliveryStopDTO2);
        deliveryStopDTO2.setId(2L);
        assertThat(deliveryStopDTO1).isNotEqualTo(deliveryStopDTO2);
        deliveryStopDTO1.setId(null);
        assertThat(deliveryStopDTO1).isNotEqualTo(deliveryStopDTO2);
    }
}
