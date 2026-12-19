package com.urlshortener.analytics.controller;

import com.urlshortener.analytics.dto.StatsResponse;
import com.urlshortener.analytics.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    // A link with no clicks (or an unknown code) simply has zero clicks
    @GetMapping("/{code}")
    public StatsResponse stats(@PathVariable String code) {
        return statsService.statsFor(code);
    }
}
