package com.urlshortener.analytics.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.urlshortener.analytics.AbstractIntegrationTest;
import com.urlshortener.analytics.model.ClickEvent;
import com.urlshortener.analytics.repository.ClickRepository;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class StatsControllerTest extends AbstractIntegrationTest {

    static final String KEY = "dev-internal-key";   // the local default

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ClickRepository clickRepository;

    @Test
    void returnsTheStatsForALink() throws Exception {
        clickRepository.save(new ClickEvent(UUID.randomUUID(), "ctrl1", Instant.now(), "https://twitter.com"));

        mockMvc.perform(get("/api/v1/stats/ctrl1").header("X-Internal-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalClicks").value(1))
                .andExpect(jsonPath("$.clicksPerHour.length()").value(24))
                .andExpect(jsonPath("$.topReferrers[0].referrer").value("https://twitter.com"));
    }

    @Test
    void anUnknownLinkHasZeroClicks() throws Exception {
        mockMvc.perform(get("/api/v1/stats/nothing").header("X-Internal-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalClicks").value(0));
    }

    @Test
    void rejectsARequestWithoutTheKey() throws Exception {
        mockMvc.perform(get("/api/v1/stats/ctrl1")).andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsARequestWithTheWrongKey() throws Exception {
        mockMvc.perform(get("/api/v1/stats/ctrl1").header("X-Internal-Key", "wrong"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void theHealthCheckNeedsNoKey() throws Exception {
        mockMvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk());
    }
}
