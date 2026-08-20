package com.example.devicemonitor.demo.kafka;

import com.example.devicemonitor.demo.config.DeviceWebSocketHandler;
import com.example.devicemonitor.demo.dtos.DeviceTelemetryEvent;
import com.example.devicemonitor.demo.dtos.ParameterValueDto;
import com.example.devicemonitor.demo.entity.Device;
import com.example.devicemonitor.demo.entity.DeviceConfiguration;
import com.example.devicemonitor.demo.repository.DeviceRepository;
import com.example.devicemonitor.demo.repository.PollingDataRepository;
import com.example.devicemonitor.demo.service.DeviceService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
public class DeviceTelemetryConsumer {

    private static final Logger log = LoggerFactory.getLogger(DeviceTelemetryConsumer.class);
    private final DeviceRepository deviceRepository;
    private final PollingDataRepository pollingDataRepository;
    private final DeviceService pollingDataService;
    private final ObjectMapper objectMapper;
    private final DeviceWebSocketHandler handler;

    public DeviceTelemetryConsumer(DeviceRepository deviceRepository, PollingDataRepository pollingDataRepository, DeviceService pollingDataService, ObjectMapper objectMapper, DeviceWebSocketHandler handler) {
        this.deviceRepository = deviceRepository;
        this.pollingDataRepository = pollingDataRepository;
        this.pollingDataService = pollingDataService;
        this.objectMapper = objectMapper;
        this.handler = handler;
    }

    @KafkaListener(topics = "device-telemetry-events", groupId = "device-monitoring-service")
    public void consume(DeviceTelemetryEvent event) throws JsonProcessingException {
        if (event == null || event.getEventId() == null || event.getDeviceId() == null) {
            log.warn("Received invalid telemetry event");
            return;
        }
        /*
         * Prevent processing the same Kafka event
         * more than once.
         */
        if (pollingDataRepository.existsByEventId(event.getEventId())) {
            log.info("Telemetry event already processed: {}", event.getEventId());
            return;
        }

        Device device = deviceRepository.findById(event.getDeviceId()).orElse(null);

        /*
         * Ignore data when the device does not exist
         * or polling was disabled.
         */
        if (device == null) {
            log.warn("Device not found for telemetry: {}", event.getDeviceId());
            return;
        }

        if (!device.isActive()) {
            log.info("Ignoring telemetry because device " + "polling is disabled: {}", event.getDeviceId());
            return;
        }

        /*
         * Ignore telemetry generated using an older
         * device configuration.
//         */
//        if (event.getConfigurationVersion() != null
//                && device.getVersion() != null
//                && !device.getVersion().equals(
//                event.getConfigurationVersion())) {
//            log.info("Ignoring old telemetry. Device: {}, " + "event version: {}, current version: {}",
//                    event.getDeviceId(),
//                    event.getConfigurationVersion(),
//                    device.getVersion());
//            return;
//        }

        /*
         * Pass the existing device entity so the
         * service does not query it again.
         */
        evaluateAlarms(device, event);
        pollingDataService.savePollingData(device, event);
        handler.sendToSubscribers(event);

    }

    private void evaluateAlarms(Device device, DeviceTelemetryEvent event) {

        Map<String, DeviceConfiguration> configMap = device.getConfigurations()
                .stream()
                .collect(Collectors.toMap(
                        config -> config.getParameterType().name(),
                        config -> config
                ));
        for (ParameterValueDto parameter : event.getConfigurations()) {
            DeviceConfiguration config = configMap.get(parameter.getParameterType());
            if (config == null) {
                continue;
            }
            Double value = parameter.getValue();
            Double min = config.getSimulationMinimum();
            Double max = config.getSimulationMaximum();
            boolean alarmActive = value != null && ((min != null && value < min) || (max != null && value > max));
            parameter.setAlarmActive(alarmActive);
        }
    }
}
