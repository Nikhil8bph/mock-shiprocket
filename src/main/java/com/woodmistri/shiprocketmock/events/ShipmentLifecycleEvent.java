package com.woodmistri.shiprocketmock.events;

import lombok.Getter;

@Getter
public class ShipmentLifecycleEvent {
    private final String eventType;
    private final String referenceId;
    private final String subject;
    private final String body;

    public ShipmentLifecycleEvent(String eventType, String referenceId, String subject, String body) {
        this.eventType = eventType;
        this.referenceId = referenceId;
        this.subject = subject;
        this.body = body;
    }
}
