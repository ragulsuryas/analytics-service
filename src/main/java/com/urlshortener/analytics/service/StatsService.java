package com.urlshortener.analytics.service;

import com.urlshortener.analytics.constant.StatsConstants;
import com.urlshortener.analytics.dto.HourCount;
import com.urlshortener.analytics.dto.StatsResponse;
import com.urlshortener.analytics.repository.StatsRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class StatsService {

    private final StatsRepository statsRepository;
    private final Clock clock;

    public StatsService(StatsRepository statsRepository, Clock clock) {
        this.statsRepository = statsRepository;
        this.clock = clock;
    }

    // Total clicks, clicks for each of the last 24 hours (zero when quiet), and the top referrers
    public StatsResponse statsFor(String code) {
        Instant currentHour = clock.instant().truncatedTo(ChronoUnit.HOURS);
        Instant firstHour = currentHour.minus(StatsConstants.HOURS_IN_CHART - 1, ChronoUnit.HOURS);

        return new StatsResponse(
                statsRepository.totalClicks(code),
                withEveryHour(statsRepository.clicksPerHour(code, firstHour), firstHour),
                statsRepository.topReferrers(code, StatsConstants.TOP_REFERRERS));
    }

    // One entry for every hour in the window, so the chart has no gaps
    private List<HourCount> withEveryHour(List<HourCount> found, Instant firstHour) {
        Map<Instant, Long> clicksByHour = found.stream()
                .collect(Collectors.toMap(HourCount::hour, HourCount::clicks));

        List<HourCount> hours = new ArrayList<>();
        for (int i = 0; i < StatsConstants.HOURS_IN_CHART; i++) {
            Instant hour = firstHour.plus(i, ChronoUnit.HOURS);
            hours.add(new HourCount(hour, clicksByHour.getOrDefault(hour, 0L)));
        }
        return hours;
    }
}
