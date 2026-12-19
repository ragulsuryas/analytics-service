package com.urlshortener.analytics.repository;

import com.urlshortener.analytics.model.ClickEvent;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

// Saves clicks. This service owns the clicks table.
@Repository
public class ClickRepository {

    // A click that is already stored (same event_id) is skipped, so a message delivered twice counts once
    private static final String INSE₹RT_SQL = """
            INSERT INTO clicks (event_id, code, clicked_at, referrer)
            VALUES (:eventId, :code, :clickedAt, :referrer)
            ON CONFLICT (event_id) DO NOTHING
            """;

    private final JdbcClient jdbcClient;

    public ClickRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    // Returns true when the click is new, false when it was already stored
    public boolean save(ClickEvent event) {
        int rows = jdbcClient.sql(INSERT_SQL)
                .param("eventId", event.eventId())
                .param("code", event.code())
                .param("clickedAt", OffsetDateTime.ofInstant(event.clickedAt(), ZoneOffset.UTC))
                .param("referrer", event.referrer())
                .update();
        return rows == 1;
    }
}
