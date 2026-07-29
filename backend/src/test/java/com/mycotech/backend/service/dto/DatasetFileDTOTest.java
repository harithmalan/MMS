package com.mycotech.backend.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DatasetFileDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DatasetFileDTO.class);
        DatasetFileDTO datasetFileDTO1 = new DatasetFileDTO();
        datasetFileDTO1.setId(1L);
        DatasetFileDTO datasetFileDTO2 = new DatasetFileDTO();
        assertThat(datasetFileDTO1).isNotEqualTo(datasetFileDTO2);
        datasetFileDTO2.setId(datasetFileDTO1.getId());
        assertThat(datasetFileDTO1).isEqualTo(datasetFileDTO2);
        datasetFileDTO2.setId(2L);
        assertThat(datasetFileDTO1).isNotEqualTo(datasetFileDTO2);
        datasetFileDTO1.setId(null);
        assertThat(datasetFileDTO1).isNotEqualTo(datasetFileDTO2);
    }
}
