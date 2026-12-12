package com.payflow.payflow.transfer;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class TransferTopicConfiguration {

    public static final String TRANSFER_EVENTS_TOPIC = "transfer-events";
    @Bean
    public NewTopic transferEventsTopic() {
        return TopicBuilder.name(TRANSFER_EVENTS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
