package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.CustomerTestSamples.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CustomerTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Customer.class);
        Customer customer1 = getCustomerSample1();
        Customer customer2 = new Customer();
        assertThat(customer1).isNotEqualTo(customer2);

        customer2.setId(customer1.getId());
        assertThat(customer1).isEqualTo(customer2);

        customer2 = getCustomerSample2();
        assertThat(customer1).isNotEqualTo(customer2);
    }

    @Test
    void farmTest() {
        Customer customer = getCustomerRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        customer.setFarm(farmBack);
        assertThat(customer.getFarm()).isEqualTo(farmBack);

        customer.farm(null);
        assertThat(customer.getFarm()).isNull();
    }
}
