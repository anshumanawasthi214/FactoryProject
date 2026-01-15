package com.project.factory.dto;

import lombok.Data;

@Data
public class Rejection {

    private String eventId;
    private String reason;

    public Rejection(String eventId, String reason) {
        this.eventId = eventId;
        this.reason = reason;
    }

   
}
