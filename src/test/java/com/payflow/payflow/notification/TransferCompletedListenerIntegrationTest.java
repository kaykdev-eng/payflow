package com.payflow.payflow.notification;

import com.payflow.payflow.TestcontainersConfiguration;
import com.payflow.payflow.transfer.TransferCompletedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.json.JsonMapper;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;


@SpringBootTest
@Import(TestcontainersConfiguration.class)
class TransferCompletedListenerIntegrationTest {

    @Autowired
    private ProcessedEventRepository repository;

    @Autowired
    private TransferCompletedListener listener;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private NotificationSender notificationSender;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void shouldProcessDuplicateEventOnlyOnce() {
        TransferCompletedEvent transferCompletedEvent = new TransferCompletedEvent(UUID.randomUUID(), 1L, new BigDecimal("100.00"), 2L, 3L,  Instant.now());
        String payload = jsonMapper.writeValueAsString(transferCompletedEvent);

        listener.onTransferCompleted(payload);
        listener.onTransferCompleted(payload);

        verify(notificationSender,  times(1)).sendTransferCompleted(any());
    }

}
