package com.example.postservice.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class KafkaConsumer {

//    @KafkaListener(topics = {"message-topic", "log-topic"}, groupId = "order-group")
//    public void listen(SimpleMessage message) {
//        System.out.println(MessageFormat.format("Consumed message: {0}", message));
//    }

    @KafkaListener(topics = "message-topic", groupId = "order-group")
    public void listenMessageTopic(@Header(KafkaHeaders.RECEIVED_TOPIC) String message) {
        log.info("Consumed message: {}", message);
    }

    @KafkaListener(topics = "log-topic", groupId = "order-group")
    public void listenLogTopic(String message, Acknowledgment ack) {
        //message 중복 체크 방지를 위한 설정 필요(Redis or DB)

        log.info("Consumed Log message: {}", message);
        ack.acknowledge();
    }
}
