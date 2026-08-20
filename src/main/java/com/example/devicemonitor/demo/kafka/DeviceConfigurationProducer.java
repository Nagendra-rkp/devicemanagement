package com.example.devicemonitor.demo.kafka;

import com.example.devicemonitor.demo.dtos.DeviceConfigurationEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class DeviceConfigurationProducer {

    private static final String TOPIC = "device-configuration-events";
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public DeviceConfigurationProducer(
            KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }
    public void publish(DeviceConfigurationEvent event) {
        kafkaTemplate.send(
                TOPIC,
                event.getDeviceId(),
                event);
    }
}
