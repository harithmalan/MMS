package com.mycotech.backend.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class InventoryMovementDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(InventoryMovementDTO.class);
        InventoryMovementDTO inventoryMovementDTO1 = new InventoryMovementDTO();
        inventoryMovementDTO1.setId(1L);
        InventoryMovementDTO inventoryMovementDTO2 = new InventoryMovementDTO();
        assertThat(inventoryMovementDTO1).isNotEqualTo(inventoryMovementDTO2);
        inventoryMovementDTO2.setId(inventoryMovementDTO1.getId());
        assertThat(inventoryMovementDTO1).isEqualTo(inventoryMovementDTO2);
        inventoryMovementDTO2.setId(2L);
        assertThat(inventoryMovementDTO1).isNotEqualTo(inventoryMovementDTO2);
        inventoryMovementDTO1.setId(null);
        assertThat(inventoryMovementDTO1).isNotEqualTo(inventoryMovementDTO2);
    }
}
