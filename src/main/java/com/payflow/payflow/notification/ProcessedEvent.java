package com.payflow.payflow.notification;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;
import org.springframework.data.domain.Persistable;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "processed_events")
@Getter
public class ProcessedEvent implements Persistable<UUID> {
    @Id
    private UUID eventId;
    @CreationTimestamp(source = SourceType.DB)
    @Column(updatable = false, nullable = false)
    private Instant processedAt;

    protected ProcessedEvent(){}

    public ProcessedEvent(UUID eventId) {
        this.eventId = Objects.requireNonNull(eventId, "Event id cannot be null");
    }

    @Override
    public UUID getId() {
        return this.eventId;
    }

    @Override
    public boolean isNew() {
        return true;
    }
}
