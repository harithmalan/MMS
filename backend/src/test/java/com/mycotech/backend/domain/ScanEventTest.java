package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.CultivationBatchTestSamples.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;
import static com.mycotech.backend.domain.InventoryItemTestSamples.*;
import static com.mycotech.backend.domain.ScanEventTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ScanEventTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ScanEvent.class);
        ScanEvent scanEvent1 = getScanEventSample1();
        ScanEvent scanEvent2 = new ScanEvent();
        assertThat(scanEvent1).isNotEqualTo(scanEvent2);

        scanEvent2.setId(scanEvent1.getId());
        assertThat(scanEvent1).isEqualTo(scanEvent2);

        scanEvent2 = getScanEventSample2();
        assertThat(scanEvent1).isNotEqualTo(scanEvent2);
    }

    @Test
    void farmTest() {
        ScanEvent scanEvent = getScanEventRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        scanEvent.setFarm(farmBack);
        assertThat(scanEvent.getFarm()).isEqualTo(farmBack);

        scanEvent.farm(null);
        assertThat(scanEvent.getFarm()).isNull();
    }

    @Test
    void batchTest() {
        ScanEvent scanEvent = getScanEventRandomSampleGenerator();
        CultivationBatch cultivationBatchBack = getCultivationBatchRandomSampleGenerator();

        scanEvent.setBatch(cultivationBatchBack);
        assertThat(scanEvent.getBatch()).isEqualTo(cultivationBatchBack);

        scanEvent.batch(null);
        assertThat(scanEvent.getBatch()).isNull();
    }

    @Test
    void inventoryItemTest() {
        ScanEvent scanEvent = getScanEventRandomSampleGenerator();
        InventoryItem inventoryItemBack = getInventoryItemRandomSampleGenerator();

        scanEvent.setInventoryItem(inventoryItemBack);
        assertThat(scanEvent.getInventoryItem()).isEqualTo(inventoryItemBack);

        scanEvent.inventoryItem(null);
        assertThat(scanEvent.getInventoryItem()).isNull();
    }
}
