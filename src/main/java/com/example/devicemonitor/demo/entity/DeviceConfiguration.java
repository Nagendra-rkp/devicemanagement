package com.example.devicemonitor.demo.entity;

import com.example.devicemonitor.demo.dtos.ParameterType;
import jakarta.persistence.*;

@Entity
@Table(
        name = "device_configurations",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {
                                "device_id",
                                "parameter_type"
                        }
                )
        }
)
public class DeviceConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long configurationId;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "parameter_type",
            nullable = false
    )
    private ParameterType parameterType;

    private String unit;

    private Double simulationMinimum;

    private Double simulationMaximum;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "device_id",
            nullable = false
    )
    private Device device;

    public DeviceConfiguration() {
    }

    public DeviceConfiguration(
            ParameterType parameterType,
            String unit,
            Double simulationMinimum,
            Double simulationMaximum) {

        this.parameterType = parameterType;
        this.unit = unit;
        this.simulationMinimum = simulationMinimum;
        this.simulationMaximum = simulationMaximum;
    }

    public Long getConfigurationId() {
        return configurationId;
    }

    public void setConfigurationId(
            Long configurationId) {

        this.configurationId = configurationId;
    }

    public ParameterType getParameterType() {
        return parameterType;
    }

    public void setParameterType(
            ParameterType parameterType) {

        this.parameterType = parameterType;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Double getSimulationMinimum() {
        return simulationMinimum;
    }

    public void setSimulationMinimum(
            Double simulationMinimum) {

        this.simulationMinimum = simulationMinimum;
    }

    public Double getSimulationMaximum() {
        return simulationMaximum;
    }

    public void setSimulationMaximum(
            Double simulationMaximum) {

        this.simulationMaximum = simulationMaximum;
    }

    public Device getDevice() {
        return device;
    }

    public void setDevice(Device device) {
        this.device = device;
    }
}

