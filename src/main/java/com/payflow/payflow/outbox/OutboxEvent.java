package com.payflow.payflow.outbox;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.SourceType;
import org.hibernate.type.SqlTypes;
import org.springframework.util.Assert;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "outbox_events")
@Getter
public class OutboxEvent {
    @Id
    private UUID id;
    @Enumerated(EnumType.STRING)
    private EventType eventType;
    @JdbcTypeCode(SqlTypes.JSON)
    private String payload;
    @CreationTimestamp(source = SourceType.DB)
    @Column(updatable = false, nullable = false)
    private Instant createdAt;
    private Instant publishedAt;

    protected OutboxEvent(){}

    public OutboxEvent(UUID id, EventType eventType, String payload) {
        this.id = Objects.requireNonNull(id, "Id cannot be null");
        this.eventType = Objects.requireNonNull(eventType, "Event type cannot be null");
        Assert.hasText(payload, "Payload cannot be null or blank");
        this.payload = payload;
    }

    public void markPublished() {
        publishedAt = Instant.now();
    }
}
