package com.project.factory.serviceImplementation;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import com.project.factory.dto.MachineStatsResponse;
import com.project.factory.entity.MachineEvents;
import com.project.factory.repository.EventRepository;
import com.project.factory.serviceInterface.StatsService;

@Service
public class StatsServiceImpl implements StatsService {

    private final EventRepository repository;

    public StatsServiceImpl(EventRepository repository) {
        this.repository = repository;
    }

    @Override
    public MachineStatsResponse getMachineStats(
            String machineId,
            Instant start,
            Instant end) {

        List<MachineEvents> events =
                repository.findByMachineIdAndEventTimeBetween(
                        machineId, start, end);

        long eventsCount = events.size();

        long defectsCount = events.stream()
                .filter(e -> e.getDefectCount() != -1)
                .mapToLong(MachineEvents::getDefectCount)
                .sum();

        double windowHours =
                Duration.between(start, end).toSeconds() / 3600.0;

        double avgDefectRate =
                windowHours == 0 ? 0 : defectsCount / windowHours;

        String status =
                avgDefectRate < 2.0 ? "Healthy" : "Warning";

        MachineStatsResponse response = new MachineStatsResponse();
        response.setMachineId(machineId);
        response.setStart(start);
        response.setEnd(end);
        response.setEventsCount(eventsCount);
        response.setDefectsCount(defectsCount);
        response.setAvgDefectRate(avgDefectRate);
        response.setStatus(status);

        return response;
    }
}
