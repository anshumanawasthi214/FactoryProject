package com.project.factory.serviceInterface;

import java.util.List;

import com.project.factory.dto.BatchResponse;
import com.project.factory.dto.EventRequest;

public interface EventService {

    BatchResponse ingestBatch(List<EventRequest> requests);
}
