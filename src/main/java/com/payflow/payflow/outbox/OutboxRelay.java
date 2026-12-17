package com.payflow.payflow.outbox;

import com.payflow.payflow.transfer.TransferTopicConfiguration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class OutboxRelay {
    private final OutboxEventRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxRelay(OutboxEventRepository repository, KafkaTemplate<String, String> kafkaTemplate) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {
        List<OutboxEvent> pendingEvents = repository.findTop100ByPublishedAtIsNullOrderByCreatedAtAsc();
        for (OutboxEvent event : pendingEvents) {
            try {
                kafkaTemplate.send(TransferTopicConfiguration.TRANSFER_EVENTS_TOPIC, event.getPayload()).get(5, TimeUnit.SECONDS);
                event.markPublished();
                System.out.println("Published event " + event.getId());
            } catch (Exception e) {
                System.out.println("Failed to publish event " + event.getId()+": " + e.getMessage());
                break;
            }
        }
    }
}
