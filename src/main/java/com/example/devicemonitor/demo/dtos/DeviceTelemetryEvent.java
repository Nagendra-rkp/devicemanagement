package com.example.devicemonitor.demo.dtos;

import java.time.Instant;
import java.util.List;

public class DeviceTelemetryEvent {

    private String eventId;
    private String deviceId;
    private Long configurationVersion;
    private Instant generatedAt;
    private List<ParameterValueDto> configurations;

    public List<ParameterValueDto> getConfigurations() {
        return configurations;
    }

    public void setConfigurations(List<ParameterValueDto> configurations) {
        this.configurations = configurations;
    }

    public DeviceTelemetryEvent() {
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public Long getConfigurationVersion() {
        return configurationVersion;
    }

    public void setConfigurationVersion(Long configurationVersion) {
        this.configurationVersion = configurationVersion;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(Instant generatedAt) {
        this.generatedAt = generatedAt;
    }

}
