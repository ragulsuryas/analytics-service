package com.urlshortener.analytics.listener;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.urlshortener.analytics.AbstractIntegrationTest;
import com.urlshortener.analytics.constant.KafkaConstants;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.core.KafkaTemplate;

class ClickListenerTest extends AbstractIntegrationTest {

    @Autowired
    private KafkaTemplate<String, String> kafka;

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void storesAClickSentToTheTopic() {
        kafka.send(KafkaConstants.CLICKS_TOPIC, "stored", json(UUID.randomUUID(), "stored"));

        waitForClicks("stored", 1);
    }

    @Test
    void countsTheSameMessageDeliveredTwiceOnce() {
        String message = json(UUID.randomUUID(), "dup");
        kafka.send(KafkaConstants.CLICKS_TOPIC, "dup", message);
        kafka.send(KafkaConstants.CLICKS_TOPIC, "dup", message);
        kafka.send(KafkaConstants.CLICKS_TOPIC, "dup", json(UUID.randomUUID(), "dup"));   // a different click behind them

        waitForClicks("dup", 2);   // the two copies count as one, plus the different click
    }

    @Test
    void skipsAnUnreadableMessageAndKeepsGoing() {
        kafka.send(KafkaConstants.CLICKS_TOPIC, "bad", "this is not json");
        kafka.send(KafkaConstants.CLICKS_TOPIC, "bad", "{\"code\":\"bad\"}");   // valid JSON but no eventId
        kafka.send(KafkaConstants.CLICKS_TOPIC, "bad", json(UUID.randomUUID(), "bad"));

        waitForClicks("bad", 1);
    }

    private String json(UUID eventId, String code) {
        return "{\"eventId\":\"%s\",\"code\":\"%s\",\"clickedAt\":\"2026-12-15T14:02:11Z\",\"referrer\":\"https://twitter.com\"}"
                .formatted(eventId, code);
    }

    private void waitForClicks(String code, long expected) {
        await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> assertThat(count(code)).isEqualTo(expected));
    }

    private long count(String code) {
        return jdbcClient.sql("SELECT count(*) FROM clicks WHERE code = :code")
                .param("code", code)
                .query(Long.class)
                .single();
    }
}
