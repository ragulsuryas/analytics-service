package com.urlshortener.analytics.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.urlshortener.analytics.AbstractIntegrationTest;
import com.urlshortener.analytics.model.ClickEvent;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class ClickRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private ClickRepository repository;

    @Autowired
    private JdbcClient jdbcClient;

    @BeforeEach
    void emptyTable() {
        jdbcClient.sql("DELETE FROM clicks").update();
    }

    @Test
    void savesANewClick() {
        ClickEvent event = new ClickEvent(UUID.randomUUID(), "abc", Instant.now(), "https://twitter.com");

        assertThat(repository.save(event)).isTrue();
        assertThat(count("abc")).isEqualTo(1);
    }

    @Test
    void ignoresTheSameClickDeliveredTwice() {
        ClickEvent event = new ClickEvent(UUID.randomUUID(), "abc", Instant.now(), null);

        assertThat(repository.save(event)).isTrue();
        assertThat(repository.save(event)).isFalse();
        assertThat(count("abc")).isEqualTo(1);
    }

    @Test
    void storesDifferentClicksOnTheSameLink() {
        repository.save(new ClickEvent(UUID.randomUUID(), "abc", Instant.now(), null));
        repository.save(new ClickEvent(UUID.randomUUID(), "abc", Instant.now(), null));

        assertThat(count("abc")).isEqualTo(2);
    }

    private long count(String code) {
        return jdbcClient.sql("SELECT count(*) FROM clicks WHERE code = :code")
                .param("code", code)
                .query(Long.class)
                .single();
    }
}
