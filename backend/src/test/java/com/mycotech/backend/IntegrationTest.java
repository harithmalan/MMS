package com.mycotech.backend;

import com.mycotech.backend.config.AsyncSyncConfiguration;
import com.mycotech.backend.config.DatabaseTestcontainer;
import com.mycotech.backend.config.JacksonConfiguration;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(
    classes = {
        MycotechBackendApp.class,
        JacksonConfiguration.class,
        AsyncSyncConfiguration.class,
        com.mycotech.backend.config.JacksonHibernateConfiguration.class,
    }
)
@ImportTestcontainers(DatabaseTestcontainer.class)
public @interface IntegrationTest {}
