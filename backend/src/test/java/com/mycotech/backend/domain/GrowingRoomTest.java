package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.FarmTestSamples.*;
import static com.mycotech.backend.domain.GrowingRoomTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class GrowingRoomTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(GrowingRoom.class);
        GrowingRoom growingRoom1 = getGrowingRoomSample1();
        GrowingRoom growingRoom2 = new GrowingRoom();
        assertThat(growingRoom1).isNotEqualTo(growingRoom2);

        growingRoom2.setId(growingRoom1.getId());
        assertThat(growingRoom1).isEqualTo(growingRoom2);

        growingRoom2 = getGrowingRoomSample2();
        assertThat(growingRoom1).isNotEqualTo(growingRoom2);
    }

    @Test
    void farmTest() {
        GrowingRoom growingRoom = getGrowingRoomRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        growingRoom.setFarm(farmBack);
        assertThat(growingRoom.getFarm()).isEqualTo(farmBack);

        growingRoom.farm(null);
        assertThat(growingRoom.getFarm()).isNull();
    }
}
