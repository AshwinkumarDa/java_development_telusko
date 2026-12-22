package com.ashwinkumard.kafka_consumer.service;

import com.ashwinkumard.kafka_consumer.model.Course;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaService {

    private String message;

    public String getMessage() {
        return message;
    }

    @KafkaListener(topics = "teluskoTopic", groupId = "teluskoConsumerGroup")
    public void consume(Course course) {
        message = course + "got the data from Kafka";
        System.out.println("kafka-consumer consumed: " + message);
    }
}
