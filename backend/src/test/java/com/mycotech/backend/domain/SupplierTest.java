package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.FarmTestSamples.*;
import static com.mycotech.backend.domain.SupplierTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SupplierTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Supplier.class);
        Supplier supplier1 = getSupplierSample1();
        Supplier supplier2 = new Supplier();
        assertThat(supplier1).isNotEqualTo(supplier2);

        supplier2.setId(supplier1.getId());
        assertThat(supplier1).isEqualTo(supplier2);

        supplier2 = getSupplierSample2();
        assertThat(supplier1).isNotEqualTo(supplier2);
    }

    @Test
    void farmTest() {
        Supplier supplier = getSupplierRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        supplier.setFarm(farmBack);
        assertThat(supplier.getFarm()).isEqualTo(farmBack);

        supplier.farm(null);
        assertThat(supplier.getFarm()).isNull();
    }
}
