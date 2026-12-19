package com.urlshortener.analytics.constant;

// The topic name and message limits are a contract with redirect-service, which sends the click events.
public final class KafkaConstants {

    public static final String CLICKS_TOPIC = "clicks";

    // Messages with the same key (the link code) go to the same partition, so clicks for one link stay in order
    public static final int CLICKS_PARTITIONS = 3;

    // One broker locally and on a small VM, so no copies of the topic
    public static final short CLICKS_REPLICAS = 1;

    // Longer referrers are cut, so one huge header cannot bloat the table
    public static final int MAX_REFERRER_LENGTH = 255;

    // When storing a click fails (for example the database is down), wait this long and try again,
    // doubling the wait each time up to the maximum. We never give up, so no click is lost.
    public static final long RETRY_FIRST_WAIT_MS = 1_000;

    public static final long RETRY_MAX_WAIT_MS = 30_000;

    private KafkaConstants() {
    }
}
