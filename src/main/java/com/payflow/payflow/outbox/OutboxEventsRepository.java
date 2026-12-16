package com.payflow.payflow.outbox;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OutboxEventsRepository extends JpaRepository<OutboxEvent, UUID> {
}
