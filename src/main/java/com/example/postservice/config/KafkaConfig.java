package com.example.postservice.config;

import java.util.Map;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.transaction.KafkaTransactionManager;

@Configuration
@Profile("!test")
public class KafkaConfig {

    @Bean
    public KafkaTransactionManager<String, Object> kafkaTransactionManager(ProducerFactory<String, Object> producerFactory) {

        return new KafkaTransactionManager<>(producerFactory);
    }

    @Bean
    public NewTopic logTopic() {
        return new NewTopic("log-topic", 3, (short) 1)
                .configs(Map.of("retention.ms", "86400000", "cleanup.policy", "delete")); // 1일 보존, delete대신 compact 설정 시 덮어쓰기
    }

    @Bean
    public NewTopic messageTopic() {
        return new NewTopic("message-topic", 3, (short) 1)
                .configs(Map.of("retention.ms", "86400000", "cleanup.policy", "delete")); // 1일 보존, delete대신 compact 설정 시 덮어쓰기
    }
}