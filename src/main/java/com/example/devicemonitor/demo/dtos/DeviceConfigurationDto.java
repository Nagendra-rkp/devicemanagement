package com.example.devicemonitor.demo.dtos;

public class DeviceConfigurationDto {

    private Long configurationId;
    private ParameterType parameterType;
    private String unit;
    private Double simulationMinimum;
    private Double simulationMaximum;

    public DeviceConfigurationDto() {
    }

    public DeviceConfigurationDto(Long configurationId, ParameterType parameterType, String unit, Double simulationMinimum, Double simulationMaximum) {
        this.configurationId = configurationId;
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
}

