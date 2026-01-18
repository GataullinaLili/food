package org.food.domain.entities;

import java.time.LocalDateTime;

public abstract class BaseEntity {
    protected final String id;
    protected final LocalDateTime createdAt;
    protected LocalDateTime updatedAt;

    protected BaseEntity(String id) {
        this.id = id;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    protected void updateTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }
}

