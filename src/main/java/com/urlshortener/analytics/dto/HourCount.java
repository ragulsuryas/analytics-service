package com.urlshortener.analytics.dto;

import java.time.Instant;

// Clicks in one hour. hour is the start of that hour, in UTC.
public record HourCount(Instant hour, long clicks) {
}
