package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.FarmTestSamples.*;
import static com.mycotech.backend.domain.InventoryItemTestSamples.*;
import static com.mycotech.backend.domain.SupplierTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class InventoryItemTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(InventoryItem.class);
        InventoryItem inventoryItem1 = getInventoryItemSample1();
        InventoryItem inventoryItem2 = new InventoryItem();
        assertThat(inventoryItem1).isNotEqualTo(inventoryItem2);

        inventoryItem2.setId(inventoryItem1.getId());
        assertThat(inventoryItem1).isEqualTo(inventoryItem2);

        inventoryItem2 = getInventoryItemSample2();
        assertThat(inventoryItem1).isNotEqualTo(inventoryItem2);
    }

    @Test
    void farmTest() {
        InventoryItem inventoryItem = getInventoryItemRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        inventoryItem.setFarm(farmBack);
        assertThat(inventoryItem.getFarm()).isEqualTo(farmBack);

        inventoryItem.farm(null);
        assertThat(inventoryItem.getFarm()).isNull();
    }

    @Test
    void supplierTest() {
        InventoryItem inventoryItem = getInventoryItemRandomSampleGenerator();
        Supplier supplierBack = getSupplierRandomSampleGenerator();

        inventoryItem.setSupplier(supplierBack);
        assertThat(inventoryItem.getSupplier()).isEqualTo(supplierBack);

        inventoryItem.supplier(null);
        assertThat(inventoryItem.getSupplier()).isNull();
    }
}
