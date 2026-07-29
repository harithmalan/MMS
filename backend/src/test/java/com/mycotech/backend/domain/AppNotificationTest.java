package com.mycotech.backend.domain;

import static com.mycotech.backend.domain.AppNotificationTestSamples.*;
import static com.mycotech.backend.domain.FarmTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class AppNotificationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(AppNotification.class);
        AppNotification appNotification1 = getAppNotificationSample1();
        AppNotification appNotification2 = new AppNotification();
        assertThat(appNotification1).isNotEqualTo(appNotification2);

        appNotification2.setId(appNotification1.getId());
        assertThat(appNotification1).isEqualTo(appNotification2);

        appNotification2 = getAppNotificationSample2();
        assertThat(appNotification1).isNotEqualTo(appNotification2);
    }

    @Test
    void farmTest() {
        AppNotification appNotification = getAppNotificationRandomSampleGenerator();
        Farm farmBack = getFarmRandomSampleGenerator();

        appNotification.setFarm(farmBack);
        assertThat(appNotification.getFarm()).isEqualTo(farmBack);

        appNotification.farm(null);
        assertThat(appNotification.getFarm()).isNull();
    }
}
