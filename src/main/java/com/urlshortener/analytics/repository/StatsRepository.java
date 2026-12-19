package com.urlshortener.analytics.repository;

import com.urlshortener.analytics.constant.StatsConstants;
import com.urlshortener.analytics.dto.HourCount;
import com.urlshortener.analytics.dto.ReferrerCount;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

// Reads click numbers for one link from the clicks table
@Repository
public class StatsRepository {

    private static final String TOTAL_SQL = "SELECT count(*) FROM clicks WHERE code = :code";

    // Hours are cut in UTC, so the buckets are the same whatever time zone the database runs in
    private static final String PER_HOUR_SQL = """
            SELECT date_trunc('hour', clicked_at AT TIME ZONE 'UTC') AS hour, count(*) AS clicks
            FROM clicks
            WHERE code = :code AND clicked_at >= :since
            GROUP BY 1
            ORDER BY 1
            """;

    private static final String TOP_REFERRERS_SQL = """
            SELECT COALESCE(NULLIF(referrer, ''), :direct) AS referrer, count(*) AS clicks
            FROM clicks
            WHERE code = :code
            GROUP BY 1
            ORDER BY clicks DESC, referrer
            LIMIT :limit
            """;

    private final JdbcClient jdbcClient;

    public StatsRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public long totalClicks(String code) {
        return jdbcClient.sql(TOTAL_SQL).param("code", code).query(Long.class).single();
    }

    // Only hours that had clicks. The service fills in the quiet ones.
    public List<HourCount> clicksPerHour(String code, Instant since) {
        return jdbcClient.sql(PER_HOUR_SQL)
                .param("code", code)
                .param("since", OffsetDateTime.ofInstant(since, ZoneOffset.UTC))
                .query((rs, row) -> new HourCount(
                        rs.getObject("hour", LocalDateTime.class).toInstant(ZoneOffset.UTC),
                        rs.getLong("clicks")))
                .list();
    }

    public List<ReferrerCount> topReferrers(String code, int limit) {
        return jdbcClient.sql(TOP_REFERRERS_SQL)
                .param("code", code)
                .param("direct", StatsConstants.NO_REFERRER)
                .param("limit", limit)
                .query((rs, row) -> new ReferrerCount(rs.getString("referrer"), rs.getLong("clicks")))
                .list();
    }
}
