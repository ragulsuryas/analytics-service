package com.urlshortener.analytics.constant;

public final class StatsConstants {

    // The hourly chart covers this many hours, ending with the current hour
    public static final int HOURS_IN_CHART = 24;

    public static final int TOP_REFERRERS = 5;

    // Clicks with no referrer (someone typed the address, or the site hides it) are shown under this name
    public static final String NO_REFERRER = "Direct";

    // Other services send their key in this header to read stats
    public static final String INTERNAL_KEY_HEADER = "X-Internal-Key";

    private StatsConstants() {
    }
}
