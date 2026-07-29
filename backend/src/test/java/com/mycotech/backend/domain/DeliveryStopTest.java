package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.CustomerTestSamples.*;
import static com.mycotech.backend.domain.DeliveryStopTestSamples.*;
import static com.mycotech.backend.domain.DistributionTripTestSamples.*;
import static com.mycotech.backend.domain.SalesOrderTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DeliveryStopTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(DeliveryStop.class);
        DeliveryStop deliveryStop1 = getDeliveryStopSample1();
        DeliveryStop deliveryStop2 = new DeliveryStop();
        assertThat(deliveryStop1).isNotEqualTo(deliveryStop2);

        deliveryStop2.setId(deliveryStop1.getId());
        assertThat(deliveryStop1).isEqualTo(deliveryStop2);

        deliveryStop2 = getDeliveryStopSample2();
        assertThat(deliveryStop1).isNotEqualTo(deliveryStop2);
    }

    @Test
    void tripTest() {
        DeliveryStop deliveryStop = getDeliveryStopRandomSampleGenerator();
        DistributionTrip distributionTripBack = getDistributionTripRandomSampleGenerator();

        deliveryStop.setTrip(distributionTripBack);
        assertThat(deliveryStop.getTrip()).isEqualTo(distributionTripBack);

        deliveryStop.trip(null);
        assertThat(deliveryStop.getTrip()).isNull();
    }

    @Test
    void salesOrderTest() {
        DeliveryStop deliveryStop = getDeliveryStopRandomSampleGenerator();
        SalesOrder salesOrderBack = getSalesOrderRandomSampleGenerator();

        deliveryStop.setSalesOrder(salesOrderBack);
        assertThat(deliveryStop.getSalesOrder()).isEqualTo(salesOrderBack);

        deliveryStop.salesOrder(null);
        assertThat(deliveryStop.getSalesOrder()).isNull();
    }

    @Test
    void customerTest() {
        DeliveryStop deliveryStop = getDeliveryStopRandomSampleGenerator();
        Customer customerBack = getCustomerRandomSampleGenerator();

        deliveryStop.setCustomer(customerBack);
        assertThat(deliveryStop.getCustomer()).isEqualTo(customerBack);

        deliveryStop.customer(null);
        assertThat(deliveryStop.getCustomer()).isNull();
    }
}
