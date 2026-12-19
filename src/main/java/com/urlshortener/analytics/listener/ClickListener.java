package com.urlshortener.analytics.listener;

import com.urlshortener.analytics.constant.KafkaConstants;
import com.urlshortener.analytics.model.ClickEvent;
import com.urlshortener.analytics.repository.ClickRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

// Receives click messages from Kafka and stores them.
@Slf4j
@Component
public class ClickListener {

    private final JsonMapper jsonMapper;
    private final ClickRepository clickRepository;
    private final Counter newClicks;
    private final Counter duplicateClicks;
    private final Counter unreadableMessages;

    public ClickListener(JsonMapper jsonMapper, ClickRepository clickRepository, MeterRegistry meterRegistry) {
        this.jsonMapper = jsonMapper;
        this.clickRepository = clickRepository;
        this.newClicks = meterRegistry.counter("clicks.consumed", "result", "new");
        this.duplicateClicks = meterRegistry.counter("clicks.consumed", "result", "duplicate");
        this.unreadableMessages = meterRegistry.counter("clicks.consumed", "result", "unreadable");
    }

    @KafkaListener(topics = KafkaConstants.CLICKS_TOPIC)
    public void onMessage(String message) {
        ClickEvent event = parse(message);
        if (event == null) {
            return;
        }
        (clickRepository.save(event) ? newClicks : duplicateClicks).increment();
    }

    // A message we cannot read is logged and skipped, so one bad message never blocks the clicks behind it
    private ClickEvent parse(String message) {
        try {
            return jsonMapper.readValue(message, ClickEvent.class);
        } catch (RuntimeException e) {
            unreadableMessages.increment();
            log.warn("Skipping a click message that could not be read: {}", e.getMessage());
            return null;
        }
    }
}
