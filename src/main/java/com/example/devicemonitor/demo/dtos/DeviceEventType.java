package com.example.devicemonitor.demo.dtos;

public final class DeviceEventType {

    public static final String CREATED =
            "DEVICE_CREATED";

    public static final String UPDATED =
            "DEVICE_UPDATED";

    public static final String ENABLED =
            "DEVICE_ENABLED";

    public static final String DISABLED =
            "DEVICE_DISABLED";

    public static final String DELETED =
            "DEVICE_DELETED";

    private DeviceEventType() {
    }
}
