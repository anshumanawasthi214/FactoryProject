package com.project.factory.dto;

import java.time.Instant;

import lombok.Data;

@Data
public class MachineStatsResponse {

    private String machineId;
    private Instant start;
    private Instant end;

    private long eventsCount;
    private long defectsCount;
    private double avgDefectRate;
    private String status;

    // getters & setters
}
