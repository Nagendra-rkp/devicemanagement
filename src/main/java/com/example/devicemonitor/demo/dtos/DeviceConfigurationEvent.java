package com.example.devicemonitor.demo.dtos;

import java.util.List;

public class DeviceConfigurationEvent {

    private String eventId;
    private String eventType;
    private String deviceId;
    private String deviceName;
    private boolean pollingEnabled;
    private Long pollingInterval;
    private Long configurationVersion;

    private List<ParameterConfigurationDto>
            configurations;

    public DeviceConfigurationEvent() {
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public boolean isPollingEnabled() {
        return pollingEnabled;
    }

    public void setPollingEnabled(
            boolean pollingEnabled) {

        this.pollingEnabled = pollingEnabled;
    }

    public Long getPollingInterval() {
        return pollingInterval;
    }

    public void setPollingInterval(
            Long pollingInterval) {

        this.pollingInterval = pollingInterval;
    }

    public Long getConfigurationVersion() {
        return configurationVersion;
    }

    public void setConfigurationVersion(
            Long configurationVersion) {

        this.configurationVersion =
                configurationVersion;
    }

    public List<ParameterConfigurationDto>
    getConfigurations() {

        return configurations;
    }

    public void setConfigurations(
            List<ParameterConfigurationDto>
                    configurations) {

        this.configurations = configurations;
    }
}

