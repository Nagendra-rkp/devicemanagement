package com.example.devicemonitor.demo.dtos;

public class ParameterConfigurationDto {

    private String parameterType;
    private String unit;
    private Double simulationMinimum;
    private Double simulationMaximum;

    public ParameterConfigurationDto() {
    }

    public String getParameterType() {
        return parameterType;
    }

    public void setParameterType(
            String parameterType) {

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

        this.simulationMinimum =
                simulationMinimum;
    }

    public Double getSimulationMaximum() {
        return simulationMaximum;
    }

    public void setSimulationMaximum(
            Double simulationMaximum) {

        this.simulationMaximum =
                simulationMaximum;
    }
}
