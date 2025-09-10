package com.example.postservice.sample;

import com.example.postservice.base.AbstractControllerTest;
import com.example.postservice.kafka.KafkaProducer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class SampleKafkaTest extends AbstractControllerTest {

    @Autowired
    private KafkaProducer kafkaProducer;

    @Test
    void testKafkaSend() throws Exception {
        kafkaProducer.send("log-topic", "Test message!");
        Thread.sleep(3000); // 응답확인을 위해 3초 정도 대기
    }
}
