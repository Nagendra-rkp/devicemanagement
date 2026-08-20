package com.example.devicemonitor.demo.dtos;

import java.util.List;

public class DeviceRequestDto {

    private String deviceId;
    private String deviceName;
    private String location;
    private boolean active;
    private Long pollingInterval;

    private List<DeviceConfigurationDto>
            configurations;

    public DeviceRequestDto() {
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

    public void setDeviceName(
            String deviceName) {
        this.deviceName = deviceName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Long getPollingInterval() {
        return pollingInterval;
    }

    public void setPollingInterval(
            Long pollingInterval) {

        this.pollingInterval = pollingInterval;
    }

    public List<DeviceConfigurationDto>
    getConfigurations() {

        return configurations;
    }

    public void setConfigurations(
            List<DeviceConfigurationDto>
                    configurations) {

        this.configurations = configurations;
    }
}

