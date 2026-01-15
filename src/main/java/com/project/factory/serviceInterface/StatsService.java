package com.project.factory.serviceInterface;

import java.time.Instant;

import com.project.factory.dto.MachineStatsResponse;

public interface StatsService {

    MachineStatsResponse getMachineStats(
            String machineId,
            Instant start,
            Instant end
    );
}
