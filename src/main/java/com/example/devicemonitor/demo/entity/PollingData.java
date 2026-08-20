package com.example.devicemonitor.demo.entity;

import com.example.devicemonitor.demo.dtos.ParameterType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
        name = "polling_data",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_event_parameter",
                        columnNames = {
                                "event_id",
                                "parameter_type"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_polling_device_time",
                        columnList = "device_id, recorded_at"
                )
        }
)
public class PollingData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long pollingDataId;

    @Column(name = "event_id", nullable = false)
    private String eventId;

    @Column(name = "parameter_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private ParameterType parameterType;

    @Column(nullable = false)
    private Double value;

    private String unit;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_polling_data_device"))
    private Device device;

    public PollingData() {
    }

    public Long getPollingDataId() {
        return pollingDataId;
    }

    public void setPollingDataId(
            Long pollingDataId) {
        this.pollingDataId = pollingDataId;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public ParameterType getParameterType() {
        return parameterType;
    }

    public void setParameterType(ParameterType parameterType) {
        this.parameterType = parameterType;
    }

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(Instant recordedAt) {
        this.recordedAt = recordedAt;
    }

    public Device getDevice() {
        return device;
    }

    public void setDevice(Device device) {
        this.device = device;
    }
}

