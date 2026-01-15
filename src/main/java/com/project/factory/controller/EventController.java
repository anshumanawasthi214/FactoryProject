package com.project.factory.controller;

import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.factory.dto.BatchResponse;
import com.project.factory.dto.EventRequest;
import com.project.factory.serviceInterface.EventService;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping("/batch")
    public BatchResponse ingest(@RequestBody List<EventRequest> requests) {
        return eventService.ingestBatch(requests);
    }
}
