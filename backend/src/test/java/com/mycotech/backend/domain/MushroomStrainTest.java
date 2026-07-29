package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.FarmTestSamples.*;
import static com.mycotech.backend.domain.MushroomStrainTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class MushroomStrainTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(MushroomStrain.class);
        MushroomStrain mushroomStrain1 = getMushroomStrainSample1();
        MushroomStrain mushroomStrain2 = new MushroomStrain();
        assertThat(mushroomStrain1).isNotEqualTo(mushroomStrain2);

        mushroomStrain2.setId(mushroomStrain1.getId());
        assertThat(mushroomStrain1).isEqualTo(mushroomStrain2);

        mushroomStrain2 = getMushroomStrainSample2();
        assertThat(mushroomStrain1).isNotEqualTo(mushroomStrain2);
    }

    @Test
    void farmTest() {
        MushroomStrain mushroomStrain = getMushroomStrainRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        mushroomStrain.setFarm(farmBack);
        assertThat(mushroomStrain.getFarm()).isEqualTo(farmBack);

        mushroomStrain.farm(null);
        assertThat(mushroomStrain.getFarm()).isNull();
    }
}
