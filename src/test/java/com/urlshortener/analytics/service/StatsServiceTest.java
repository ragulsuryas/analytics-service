package com.urlshortener.analytics.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.urlshortener.analytics.AbstractIntegrationTest;
import com.urlshortener.analytics.dto.StatsResponse;
import com.urlshortener.analytics.model.ClickEvent;
import com.urlshortener.analytics.repository.ClickRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

// The numbers, checked against a real database with a fixed clock
class StatsServiceTest extends AbstractIntegrationTest {

    static final Instant NOW = Instant.parse("2026-12-15T14:30:00Z");

    @Autowired
    ClickRepository clickRepository;

    @Autowired
    JdbcClient jdbcClient;

    StatsService service;

    @BeforeEach
    void setUp() {
        jdbcClient.sql("DELETE FROM clicks").update();
        service = new StatsService(new com.urlshortener.analytics.repository.StatsRepository(jdbcClient),
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void aLinkWithNoClicksHasZeroEverywhere() {
        StatsResponse stats = service.statsFor("none");

        assertThat(stats.totalClicks()).isZero();
        assertThat(stats.clicksPerHour()).hasSize(24).allMatch(hour -> hour.clicks() == 0);
        assertThat(stats.topReferrers()).isEmpty();
    }

    @Test
    void countsTotalClicksForOnlyThatLink() {
        click("abc", NOW, null);
        click("abc", NOW.minus(3, ChronoUnit.DAYS), null);   // old, still counts in the total
        click("other", NOW, null);

        assertThat(service.statsFor("abc").totalClicks()).isEqualTo(2);
    }

    @Test
    void theChartCoversTheLast24HoursEndingWithTheCurrentHour() {
        StatsResponse stats = service.statsFor("abc");

        assertThat(stats.clicksPerHour().get(0).hour()).isEqualTo(Instant.parse("2026-12-14T15:00:00Z"));
        assertThat(stats.clicksPerHour().get(23).hour()).isEqualTo(Instant.parse("2026-12-15T14:00:00Z"));
    }

    @Test
    void groupsClicksIntoTheirHour() {
        click("abc", Instant.parse("2026-12-15T14:05:00Z"), null);
        click("abc", Instant.parse("2026-12-15T14:55:00Z"), null);
        click("abc", Instant.parse("2026-12-15T12:10:00Z"), null);

        StatsResponse stats = service.statsFor("abc");

        assertThat(stats.clicksPerHour().get(23).clicks()).isEqualTo(2);   // 14:00
        assertThat(stats.clicksPerHour().get(22).clicks()).isZero();       // 13:00 is quiet but still listed
        assertThat(stats.clicksPerHour().get(21).clicks()).isEqualTo(1);   // 12:00
    }

    @Test
    void clicksOlderThanTheChartAreLeftOutOfIt() {
        click("abc", Instant.parse("2026-12-14T14:59:00Z"), null);   // just before the first hour

        StatsResponse stats = service.statsFor("abc");

        assertThat(stats.totalClicks()).isEqualTo(1);
        assertThat(stats.clicksPerHour()).allMatch(hour -> hour.clicks() == 0);
    }

    @Test
    void listsTopReferrersMostFirstAndNamesMissingOnesDirect() {
        click("abc", NOW, "https://twitter.com");
        click("abc", NOW, "https://twitter.com");
        click("abc", NOW, "https://news.example");
        click("abc", NOW, null);
        click("abc", NOW, "");

        StatsResponse stats = service.statsFor("abc");

        assertThat(stats.topReferrers()).extracting("referrer", "clicks")
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("Direct", 2L),
                        org.assertj.core.groups.Tuple.tuple("https://twitter.com", 2L),
                        org.assertj.core.groups.Tuple.tuple("https://news.example", 1L));
    }

    @Test
    void showsAtMostFiveReferrers() {
        for (int i = 1; i <= 8; i++) {
            click("abc", NOW, "https://site" + i + ".example");
        }

        assertThat(service.statsFor("abc").topReferrers()).hasSize(5);
    }

    private void click(String code, Instant at, String referrer) {
        clickRepository.save(new ClickEvent(UUID.randomUUID(), code, at, referrer));
    }
}
