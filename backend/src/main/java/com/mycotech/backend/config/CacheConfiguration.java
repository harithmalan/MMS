package com.mycotech.backend.config;

import com.github.benmanes.caffeine.jcache.configuration.CaffeineConfiguration;
import java.util.OptionalLong;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.cache.autoconfigure.JCacheManagerCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tech.jhipster.config.JHipsterProperties;

@Configuration
@EnableCaching
public class CacheConfiguration {

    private final javax.cache.configuration.Configuration<Object, Object> jcacheConfiguration;

    public CacheConfiguration(JHipsterProperties jHipsterProperties) {
        JHipsterProperties.Cache.Caffeine caffeine = jHipsterProperties.getCache().getCaffeine();

        CaffeineConfiguration<Object, Object> caffeineConfiguration = new CaffeineConfiguration<>();
        caffeineConfiguration.setMaximumSize(OptionalLong.of(caffeine.getMaxEntries()));
        caffeineConfiguration.setExpireAfterWrite(OptionalLong.of(TimeUnit.SECONDS.toNanos(caffeine.getTimeToLiveSeconds())));
        caffeineConfiguration.setStatisticsEnabled(true);
        jcacheConfiguration = caffeineConfiguration;
    }

    @Bean
    public JCacheManagerCustomizer cacheManagerCustomizer() {
        return cm -> {
            createCache(cm, com.mycotech.backend.repository.UserRepository.USERS_BY_LOGIN_CACHE);
            createCache(cm, com.mycotech.backend.repository.UserRepository.USERS_BY_EMAIL_CACHE);
            createCache(cm, com.mycotech.backend.domain.Authority.class.getName());
            createCache(cm, com.mycotech.backend.domain.Farm.class.getName());
            createCache(cm, com.mycotech.backend.domain.FarmMember.class.getName());
            createCache(cm, com.mycotech.backend.domain.GrowingRoom.class.getName());
            createCache(cm, com.mycotech.backend.domain.MushroomStrain.class.getName());
            createCache(cm, com.mycotech.backend.domain.CultivationBatch.class.getName());
            createCache(cm, com.mycotech.backend.domain.CultivationLog.class.getName());
            createCache(cm, com.mycotech.backend.domain.BatchIssue.class.getName());
            createCache(cm, com.mycotech.backend.domain.FarmTask.class.getName());
            createCache(cm, com.mycotech.backend.domain.AppNotification.class.getName());
            createCache(cm, com.mycotech.backend.domain.Supplier.class.getName());
            createCache(cm, com.mycotech.backend.domain.InventoryItem.class.getName());
            createCache(cm, com.mycotech.backend.domain.InventoryMovement.class.getName());
            createCache(cm, com.mycotech.backend.domain.Product.class.getName());
            createCache(cm, com.mycotech.backend.domain.HarvestRecord.class.getName());
            createCache(cm, com.mycotech.backend.domain.Customer.class.getName());
            createCache(cm, com.mycotech.backend.domain.SalesOrder.class.getName());
            createCache(cm, com.mycotech.backend.domain.SalesOrderLine.class.getName());
            createCache(cm, com.mycotech.backend.domain.DemandRecord.class.getName());
            createCache(cm, com.mycotech.backend.domain.DistributionTrip.class.getName());
            createCache(cm, com.mycotech.backend.domain.DeliveryStop.class.getName());
            createCache(cm, com.mycotech.backend.domain.DailySummary.class.getName());
            createCache(cm, com.mycotech.backend.domain.DatasetFile.class.getName());
            createCache(cm, com.mycotech.backend.domain.ScanEvent.class.getName());
            // jhipster-needle-caffeine-add-entry
        };
    }

    private void createCache(javax.cache.CacheManager cm, String cacheName) {
        javax.cache.Cache<Object, Object> cache = cm.getCache(cacheName);
        if (cache != null) {
            cache.clear();
        } else {
            cm.createCache(cacheName, jcacheConfiguration);
        }
    }
}
