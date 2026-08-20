package com.example.devicemonitor.demo.dtos;

public class ParameterValueDto {

    private String parameterType;
    private String unit;
    private Double value;
    private boolean isAlarmActive;

    public boolean isAlarmActive() {
        return isAlarmActive;
    }

    public void setAlarmActive(boolean alarmActive) {
        isAlarmActive = alarmActive;
    }

    public ParameterValueDto() {
    }

    public ParameterValueDto(String parameterType, String unit, Double value) {
        this.parameterType = parameterType;
        this.unit = unit;
        this.value = value;
    }

    public String getParameterType() {
        return parameterType;
    }

    public void setParameterType(String parameterType) {
        this.parameterType = parameterType;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }
}

