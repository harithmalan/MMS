package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.FarmMemberTestSamples.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class FarmMemberTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(FarmMember.class);
        FarmMember farmMember1 = getFarmMemberSample1();
        FarmMember farmMember2 = new FarmMember();
        assertThat(farmMember1).isNotEqualTo(farmMember2);

        farmMember2.setId(farmMember1.getId());
        assertThat(farmMember1).isEqualTo(farmMember2);

        farmMember2 = getFarmMemberSample2();
        assertThat(farmMember1).isNotEqualTo(farmMember2);
    }

    @Test
    void farmTest() {
        FarmMember farmMember = getFarmMemberRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        farmMember.setFarm(farmBack);
        assertThat(farmMember.getFarm()).isEqualTo(farmBack);

        farmMember.farm(null);
        assertThat(farmMember.getFarm()).isNull();
    }
}
