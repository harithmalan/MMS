package com.mycotech.backend.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class MushroomStrainDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(MushroomStrainDTO.class);
        MushroomStrainDTO mushroomStrainDTO1 = new MushroomStrainDTO();
        mushroomStrainDTO1.setId(1L);
        MushroomStrainDTO mushroomStrainDTO2 = new MushroomStrainDTO();
        assertThat(mushroomStrainDTO1).isNotEqualTo(mushroomStrainDTO2);
        mushroomStrainDTO2.setId(mushroomStrainDTO1.getId());
        assertThat(mushroomStrainDTO1).isEqualTo(mushroomStrainDTO2);
        mushroomStrainDTO2.setId(2L);
        assertThat(mushroomStrainDTO1).isNotEqualTo(mushroomStrainDTO2);
        mushroomStrainDTO1.setId(null);
        assertThat(mushroomStrainDTO1).isNotEqualTo(mushroomStrainDTO2);
    }
}
