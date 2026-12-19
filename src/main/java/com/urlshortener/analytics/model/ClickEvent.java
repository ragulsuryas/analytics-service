package com.urlshortener.analytics.model;

import com.urlshortener.analytics.constant.KafkaConstants;
import java.time.Instant;
import java.util.UUID;

// One click, as sent by redirect-service. The field names are a contract between the two services.
public record ClickEvent(UUID eventId, String code, Instant clickedAt, String referrer) {

    public ClickEvent {
        if (eventId == null || clickedAt == null || code == null || code.isBlank()) {
            throw new IllegalArgumentException("A click event needs eventId, code and clickedAt");
        }
        referrer = shortened(referrer);
    }

    private static String shortened(String referrer) {
        if (referrer == null || referrer.length() <= KafkaConstants.MAX_REFERRER_LENGTH) {
            return referrer;
        }
        return referrer.substring(0, KafkaConstants.MAX_REFERRER_LENGTH);
    }
}
