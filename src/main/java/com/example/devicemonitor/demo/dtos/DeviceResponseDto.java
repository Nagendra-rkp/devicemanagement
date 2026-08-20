package com.example.devicemonitor.demo.dtos;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class DeviceResponseDto {

    private String deviceId;
    private String deviceName;
    private String location;
    private boolean active;
    private Long pollingInterval;
    private LocalDateTime createdDate;
    private List<DeviceConfigurationDto> configurations;

    public DeviceResponseDto(String deviceId,
                             String deviceName,
                             String location,
                             boolean active,
                             List<DeviceConfigurationDto> configurations, long pollingInterval, LocalDateTime createdDate) {

        this.deviceId = deviceId;
        this.deviceName = deviceName;
        this.location = location;
        this.active = active;
        this.configurations = configurations;
        this.pollingInterval = pollingInterval;
        this.createdDate = createdDate;
    }
}
