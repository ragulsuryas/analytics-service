package com.urlshortener.analytics.config;

import com.urlshortener.analytics.constant.KafkaConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.ExponentialBackOff;

@Configuration
public class KafkaConsumerConfig {

    // If storing a click fails, the same message is tried again after a growing pause, and the ones behind it wait.
    // Without this, Kafka's default would give up after a few quick tries and skip the click.
    // Unreadable messages never reach this: the listener already skips those.
    @Bean
    public DefaultErrorHandler errorHandler() {
        ExponentialBackOff backOff = new ExponentialBackOff(KafkaConstants.RETRY_FIRST_WAIT_MS, 2.0);
        backOff.setMaxInterval(KafkaConstants.RETRY_MAX_WAIT_MS);   // no limit on attempts or total time
        return new DefaultErrorHandler(backOff);
    }
}
