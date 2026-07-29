package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.CultivationBatchTestSamples.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;
import static com.mycotech.backend.domain.InventoryItemTestSamples.*;
import static com.mycotech.backend.domain.InventoryMovementTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class InventoryMovementTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(InventoryMovement.class);
        InventoryMovement inventoryMovement1 = getInventoryMovementSample1();
        InventoryMovement inventoryMovement2 = new InventoryMovement();
        assertThat(inventoryMovement1).isNotEqualTo(inventoryMovement2);

        inventoryMovement2.setId(inventoryMovement1.getId());
        assertThat(inventoryMovement1).isEqualTo(inventoryMovement2);

        inventoryMovement2 = getInventoryMovementSample2();
        assertThat(inventoryMovement1).isNotEqualTo(inventoryMovement2);
    }

    @Test
    void farmTest() {
        InventoryMovement inventoryMovement = getInventoryMovementRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        inventoryMovement.setFarm(farmBack);
        assertThat(inventoryMovement.getFarm()).isEqualTo(farmBack);

        inventoryMovement.farm(null);
        assertThat(inventoryMovement.getFarm()).isNull();
    }

    @Test
    void itemTest() {
        InventoryMovement inventoryMovement = getInventoryMovementRandomSampleGenerator();
        InventoryItem inventoryItemBack = getInventoryItemRandomSampleGenerator();

        inventoryMovement.setItem(inventoryItemBack);
        assertThat(inventoryMovement.getItem()).isEqualTo(inventoryItemBack);

        inventoryMovement.item(null);
        assertThat(inventoryMovement.getItem()).isNull();
    }

    @Test
    void batchTest() {
        InventoryMovement inventoryMovement = getInventoryMovementRandomSampleGenerator();
        CultivationBatch cultivationBatchBack = getCultivationBatchRandomSampleGenerator();

        inventoryMovement.setBatch(cultivationBatchBack);
        assertThat(inventoryMovement.getBatch()).isEqualTo(cultivationBatchBack);

        inventoryMovement.batch(null);
        assertThat(inventoryMovement.getBatch()).isNull();
    }
}
