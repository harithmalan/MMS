package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.DatasetFileTestSamples.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DatasetFileTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DatasetFile.class);
        DatasetFile datasetFile1 = getDatasetFileSample1();
        DatasetFile datasetFile2 = new DatasetFile();
        assertThat(datasetFile1).isNotEqualTo(datasetFile2);

        datasetFile2.setId(datasetFile1.getId());
        assertThat(datasetFile1).isEqualTo(datasetFile2);

        datasetFile2 = getDatasetFileSample2();
        assertThat(datasetFile1).isNotEqualTo(datasetFile2);
    }

    @Test
    void farmTest() {
        DatasetFile datasetFile = getDatasetFileRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        datasetFile.setFarm(farmBack);
        assertThat(datasetFile.getFarm()).isEqualTo(farmBack);

        datasetFile.farm(null);
        assertThat(datasetFile.getFarm()).isNull();
    }
}
