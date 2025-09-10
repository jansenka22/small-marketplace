package com.marketplace.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic balanceEventsTopic() {
        return TopicBuilder.name("balance-events")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic purchaseEventsTopic() {
        return TopicBuilder.name("purchase-events")
                .partitions(3)
                .replicas(1)
                .build();
    }
}