package com.project.factory.dto;

import java.time.Instant;

import lombok.Data;

@Data
public class EventRequest {

    private String eventId;
    private Instant eventTime;
    private String machineId;
    private long durationMs;
    private int defectCount;

    // getters + setters
}
