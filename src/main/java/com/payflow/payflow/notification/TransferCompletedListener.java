package com.payflow.payflow.notification;

import com.payflow.payflow.transfer.TransferCompletedEvent;
import com.payflow.payflow.transfer.TransferTopicConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Service
public class TransferCompletedListener {
    private final ProcessedEventRepository repository;
    private final JsonMapper jsonMapper;
    private final NotificationSender notificationSender;

    public TransferCompletedListener(ProcessedEventRepository repository, JsonMapper jsonMapper, NotificationSender notificationSender) {
        this.repository = repository;
        this.jsonMapper = jsonMapper;
        this.notificationSender = notificationSender;
    }

    @KafkaListener(topics = TransferTopicConfiguration.TRANSFER_EVENTS_TOPIC, groupId = "notification")
    public void onTransferCompleted(String payload) {
        TransferCompletedEvent eventReceived = jsonMapper.readValue(payload, TransferCompletedEvent.class);
        try {
            repository.save(new ProcessedEvent(eventReceived.eventId()));
            notificationSender.sendTransferCompleted(eventReceived);
        } catch (DataIntegrityViolationException e) {
            log.info("Event {} already processed, skipping", eventReceived.eventId());
        }
    }
}
