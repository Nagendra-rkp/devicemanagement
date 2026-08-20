package com.example.devicemonitor.demo.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "devices")
public class Device {

    @Id
    @Column(name = "device_id")
    private String deviceId;

    @Column(nullable = false)
    private String deviceName;

    private String location;

    private boolean active;

    private Long pollingInterval;

    @Version
    @Column(name = "version")
    private Long version;

    public Long getVersion() {
        return version;
    }

    @OneToMany(mappedBy = "device", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER
    )
    private List<DeviceConfiguration> configurations = new ArrayList<>();

    @OneToMany(mappedBy = "device", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PollingData> pollingData = new ArrayList<>();

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    @CreationTimestamp
    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate;

    public void setVersion(Long version) {
        this.version = version;
    }

    public Device() {
    }

    public void addConfiguration(
            DeviceConfiguration configuration) {

        configuration.setDevice(this);
        configurations.add(configuration);
    }

    public void clearConfigurations() {
        configurations.clear();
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

    public List<DeviceConfiguration>
    getConfigurations() {

        return configurations;
    }

    public void setConfigurations(
            List<DeviceConfiguration> configurations) {

        this.configurations = configurations;
    }

    public void addPollingData(
            PollingData data) {

        data.setDevice(this);
        pollingData.add(data);
    }

    public void removePollingData(
            PollingData data) {

        pollingData.remove(data);
        data.setDevice(null);
    }

    public List<PollingData> getPollingData() {
        return pollingData;
    }

    public void setPollingData(
            List<PollingData> pollingData) {

        this.pollingData = pollingData;
    }
}

