package com.project.factory.entity;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

@Entity
@Table(name = "machine_events", uniqueConstraints = {
    @UniqueConstraint(columnNames = "eventId")
})
@Data
public class MachineEvents{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String eventId;

    private Instant eventTime;

    private Instant receivedTime;

    private String machineId;

    private long durationMs;

    private int defectCount;

    // getters + setters
}
