package org.food.cqrs;

import java.time.LocalDateTime;
import java.util.UUID;

// Базовый класс команд
abstract class CustomerOrderCommand {
    private final String commandId;
    private final LocalDateTime timestamp;

    protected CustomerOrderCommand() {
        this.commandId = UUID.randomUUID().toString();
        this.timestamp = LocalDateTime.now();
    }

    public String getCommandId() { return commandId; }
    public LocalDateTime getTimestamp() { return timestamp; }
}