package com.urlshortener.analytics.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.urlshortener.analytics.AbstractIntegrationTest;
import com.urlshortener.analytics.constant.KafkaConstants;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.TopicDescription;
import org.junit.jupiter.api.Test;

class KafkaTopicConfigTest extends AbstractIntegrationTest {

    @Test
    void clicksTopicIsCreatedOnStartupWithThreePartitions() throws Exception {
        try (AdminClient admin = AdminClient.create(Map.<String, Object>of("bootstrap.servers", KAFKA.getBootstrapServers()))) {
            TopicDescription topic = admin.describeTopics(List.of(KafkaConstants.CLICKS_TOPIC))
                    .allTopicNames().get().get(KafkaConstants.CLICKS_TOPIC);

            assertThat(topic.partitions()).hasSize(KafkaConstants.CLICKS_PARTITIONS);
        }
    }
}
