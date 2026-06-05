package com.urlshortener.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Kafka topic definitions.
 * Spring will auto-create these topics if they don't exist
 * (controlled by spring.kafka.admin.auto-create flag).
 */
@Configuration
public class KafkaConfig {

    @Value("${kafka.topics.click-events}")
    private String clickEventsTopic;

    @Value("${kafka.topics.click-events-dlt}")
    private String clickEventsDltTopic;

    @Bean
    public NewTopic clickEventsTopic() {
        return TopicBuilder.name(clickEventsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic clickEventsDltTopic() {
        return TopicBuilder.name(clickEventsDltTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
