package com.project.factory.validation;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Component;

import com.project.factory.dto.EventRequest;

@Component
public class EventValidator {

    private static final long MAX_DURATION_MS = 6 * 60 * 60 * 1000;

    public void validate(EventRequest event) {

        if (event.getDurationMs() < 0 || event.getDurationMs() > MAX_DURATION_MS) {
            throw new IllegalArgumentException("INVALID_DURATION");
        }

        Instant now = Instant.now();
        if (event.getEventTime().isAfter(now.plus(15, ChronoUnit.MINUTES))) {
            throw new IllegalArgumentException("FUTURE_EVENT_TIME");
        }
    }
}
