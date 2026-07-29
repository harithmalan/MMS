package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.CustomerTestSamples.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;
import static com.mycotech.backend.domain.SalesOrderTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class SalesOrderTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(SalesOrder.class);
        SalesOrder salesOrder1 = getSalesOrderSample1();
        SalesOrder salesOrder2 = new SalesOrder();
        assertThat(salesOrder1).isNotEqualTo(salesOrder2);

        salesOrder2.setId(salesOrder1.getId());
        assertThat(salesOrder1).isEqualTo(salesOrder2);

        salesOrder2 = getSalesOrderSample2();
        assertThat(salesOrder1).isNotEqualTo(salesOrder2);
    }

    @Test
    void farmTest() {
        SalesOrder salesOrder = getSalesOrderRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        salesOrder.setFarm(farmBack);
        assertThat(salesOrder.getFarm()).isEqualTo(farmBack);

        salesOrder.farm(null);
        assertThat(salesOrder.getFarm()).isNull();
    }

    @Test
    void customerTest() {
        SalesOrder salesOrder = getSalesOrderRandomSampleGenerator();
        Customer customerBack = getCustomerRandomSampleGenerator();

        salesOrder.setCustomer(customerBack);
        assertThat(salesOrder.getCustomer()).isEqualTo(customerBack);

        salesOrder.customer(null);
        assertThat(salesOrder.getCustomer()).isNull();
    }
}
