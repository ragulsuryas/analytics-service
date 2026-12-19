package com.urlshortener.analytics.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ClickEventTest {

    @Test
    void keepsAValidEventAsItIs() {
        ClickEvent event = new ClickEvent(UUID.randomUUID(), "abc", Instant.now(), "https://twitter.com");

        assertThat(event.code()).isEqualTo("abc");
        assertThat(event.referrer()).isEqualTo("https://twitter.com");
    }

    @Test
    void allowsAMissingReferrer() {
        ClickEvent event = new ClickEvent(UUID.randomUUID(), "abc", Instant.now(), null);

        assertThat(event.referrer()).isNull();
    }

    @Test
    void cutsAVeryLongReferrer() {
        ClickEvent event = new ClickEvent(UUID.randomUUID(), "abc", Instant.now(), "x".repeat(1000));

        assertThat(event.referrer()).hasSize(255);
    }

    @Test
    void rejectsAMissingEventId() {
        assertThatThrownBy(() -> new ClickEvent(null, "abc", Instant.now(), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsABlankCode() {
        assertThatThrownBy(() -> new ClickEvent(UUID.randomUUID(), " ", Instant.now(), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsAMissingTime() {
        assertThatThrownBy(() -> new ClickEvent(UUID.randomUUID(), "abc", null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
