package com.project.factory.serviceImplementation;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.project.factory.dto.BatchResponse;
import com.project.factory.dto.EventRequest;
import com.project.factory.dto.Rejection;
import com.project.factory.entity.MachineEvents;
import com.project.factory.repository.EventRepository;
import com.project.factory.serviceInterface.EventService;
import com.project.factory.validation.EventValidator;

import jakarta.transaction.Transactional;

@Service
public class EventServiceImpl implements EventService {

    private final EventRepository repository;
    private final EventValidator validator;

    public EventServiceImpl(EventRepository repository,
                            EventValidator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    @Override
    @Transactional
    public BatchResponse ingestBatch(List<EventRequest> requests) {

        BatchResponse response = new BatchResponse();

        if (requests == null || requests.isEmpty()) {
            return response;
        }

        // 1️⃣ Capture time once
        Instant now = Instant.now();

        // 2️⃣ Extract all eventIds
        List<String> eventIds = requests.stream()
                .map(EventRequest::getEventId)
                .toList(); 

        // 3️⃣ Fetch existing events in ONE query
        Map<String, MachineEvents> existingEventMap =
                repository.findByEventIdIn(eventIds)
                        .stream()
                        .collect(Collectors.toMap(
                                MachineEvents::getEventId,
                                e -> e
                        ));

        // 4️⃣ Prepare batch lists
        List<MachineEvents> toInsert = new ArrayList<>();
        List<MachineEvents> toUpdate = new ArrayList<>();

        // 5️⃣ Process requests in-memory
        for (EventRequest request : requests) {
            try {
                validator.validate(request);

                MachineEvents existing = existingEventMap.get(request.getEventId());

                // NEW EVENT
                if (existing == null) {
                    toInsert.add(toEntity(request, now));
                    response.setAccepted(response.getAccepted() + 1);
                    continue;
                }

                // DEDUP - same payload
                if (isSamePayload(existing, request)) {
                    response.setDeduped(response.getDeduped() + 1);
                    continue;
                }

                // DEDUP - older event
                if (existing.getReceivedTime().isAfter(now)) {
                    response.setDeduped(response.getDeduped() + 1);
                    continue;
                }

                // UPDATE
                updateEntity(existing, request, now);
                toUpdate.add(existing);
                response.setUpdated(response.getUpdated() + 1);

            } catch (Exception ex) {
                response.setRejected(response.getRejected() + 1);
                response.getRejections()
                        .add(new Rejection(request.getEventId(), ex.getMessage()));
            }
        }

        // 6️⃣ Batch DB operations
        if (!toInsert.isEmpty()) {
            repository.saveAll(toInsert);
        }

        if (!toUpdate.isEmpty()) {
            repository.saveAll(toUpdate);
        }

        return response;
    }

    private boolean isSamePayload(MachineEvents existing,
                                 EventRequest request) {
        return existing.getEventTime().equals(request.getEventTime())
                && existing.getMachineId().equals(request.getMachineId())
                && existing.getDurationMs() == request.getDurationMs()
                && existing.getDefectCount() == request.getDefectCount();
    }

    private MachineEvents toEntity(EventRequest request,
                                   Instant receivedTime) {
        MachineEvents event = new MachineEvents();
        event.setEventId(request.getEventId());
        event.setEventTime(request.getEventTime());
        event.setMachineId(request.getMachineId());
        event.setDurationMs(request.getDurationMs());
        event.setDefectCount(request.getDefectCount());
        event.setReceivedTime(receivedTime);
        return event;
    }

    private void updateEntity(MachineEvents existing,
                              EventRequest request,
                              Instant receivedTime) {

        existing.setEventTime(request.getEventTime());
        existing.setMachineId(request.getMachineId());
        existing.setDurationMs(request.getDurationMs());
        existing.setDefectCount(request.getDefectCount());
        existing.setReceivedTime(receivedTime);
    }
}
