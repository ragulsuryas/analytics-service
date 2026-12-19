package com.urlshortener.analytics.config;

import com.urlshortener.analytics.constant.KafkaConstants;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

// Creates the clicks topic on startup if it does not exist yet. An existing topic is left as it is.
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic clicksTopic() {
        return TopicBuilder.name(KafkaConstants.CLICKS_TOPIC)
                .partitions(KafkaConstants.CLICKS_PARTITIONS)
                .replicas(KafkaConstants.CLICKS_REPLICAS)
                .build();
    }
}
