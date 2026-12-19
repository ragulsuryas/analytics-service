package com.urlshortener.analytics.listener;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import com.urlshortener.analytics.AbstractIntegrationTest;
import com.urlshortener.analytics.constant.KafkaConstants;
import com.urlshortener.analytics.model.ClickEvent;
import com.urlshortener.analytics.repository.ClickRepository;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

// If the database fails while storing a click, the click must be tried again, not lost
class DatabaseOutageTest extends AbstractIntegrationTest {

    @MockitoSpyBean
    ClickRepository clickRepository;

    @Autowired
    KafkaTemplate<String, String> kafka;

    @Autowired
    JdbcClient jdbcClient;

    @Test
    void aClickIsStoredAfterTheDatabaseComesBack() {
        // The first two attempts fail, as if the database were down, then it works again
        doThrow(new DataAccessResourceFailureException("database down"))
                .doThrow(new DataAccessResourceFailureException("database down"))
                .doCallRealMethod()
                .when(clickRepository).save(any(ClickEvent.class));

        kafka.send(KafkaConstants.CLICKS_TOPIC, "outage",
                "{\"eventId\":\"%s\",\"code\":\"outage\",\"clickedAt\":\"2026-12-15T14:02:11Z\"}".formatted(UUID.randomUUID()));

        await().atMost(Duration.ofSeconds(30)).untilAsserted(() -> assertThat(
                jdbcClient.sql("SELECT count(*) FROM clicks WHERE code = 'outage'").query(Long.class).single()).isEqualTo(1));
    }
}
