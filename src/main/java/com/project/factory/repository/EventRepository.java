package com.project.factory.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.factory.entity.MachineEvents;

public interface EventRepository extends JpaRepository<MachineEvents, Long> {

    Optional<MachineEvents> findByEventId(String eventId);
    
    List<MachineEvents> findByEventIdIn(List<String> eventIds);


    List<MachineEvents> findByMachineIdAndEventTimeBetween(
            String machineId, Instant start, Instant end);
}
