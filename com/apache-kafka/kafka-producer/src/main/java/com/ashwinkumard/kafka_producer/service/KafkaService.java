package com.ashwinkumard.kafka_producer.service;

import com.ashwinkumard.kafka_producer.model.Course;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaService {

    @Autowired
    private KafkaTemplate<String, Course> kafkaTemplate;

    public String sendMessage(Course course) {

        kafkaTemplate.send("teluskoTopic", "course", course);
        return "Course message send to kafka server";
    }
}
