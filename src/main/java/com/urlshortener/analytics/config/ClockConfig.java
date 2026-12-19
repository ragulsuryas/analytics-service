package com.urlshortener.analytics.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    // A bean, so tests can replace the time
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
