package org.food.cqrs;

import java.time.LocalDateTime;
import java.util.UUID;

// События
abstract class CustomerOrderEvent {
    private final String eventId;
    private final LocalDateTime timestamp;

    protected CustomerOrderEvent() {
        this.eventId = UUID.randomUUID().toString();
        this.timestamp = LocalDateTime.now();
    }

    public String getEventId() { return eventId; }
    public LocalDateTime getTimestamp() { return timestamp; }
}

