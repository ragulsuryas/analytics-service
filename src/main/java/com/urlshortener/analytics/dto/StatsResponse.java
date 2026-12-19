package com.urlshortener.analytics.dto;

import java.util.List;

// Click numbers for one link
public record StatsResponse(long totalClicks, List<HourCount> clicksPerHour, List<ReferrerCount> topReferrers) {
}
