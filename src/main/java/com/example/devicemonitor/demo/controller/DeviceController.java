package com.example.devicemonitor.demo.controller;

import com.example.devicemonitor.demo.dtos.DeviceConfigurationDto;
import com.example.devicemonitor.demo.dtos.DeviceRequestDto;
import com.example.devicemonitor.demo.dtos.DeviceResponseDto;
import com.example.devicemonitor.demo.dtos.SimulatorDevice;
import com.example.devicemonitor.demo.service.DeviceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/device")
@RestController
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @PostMapping("/createdevice")
    public ResponseEntity<DeviceResponseDto> createDevice(@RequestBody DeviceRequestDto deviceRequestDto) {
        DeviceResponseDto deviceService1 = deviceService.create(deviceRequestDto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(deviceService1);
    }

    @GetMapping("/get-alldevices")
    public List<DeviceResponseDto> getAllDevices() {
        return deviceService.getAllDevices();
    }

    @GetMapping("/get-allenableddevices")
    public List<SimulatorDevice> getAllEnabledDevices() {
        return deviceService.getAllEnabledDevices();
    }

    @PatchMapping("/{deviceId}/polling")
    public DeviceResponseDto changePollingStatus(@PathVariable String deviceId, @RequestParam boolean enabled)
    {
        return deviceService.changePollingStatus(deviceId, enabled);
    }

    @DeleteMapping("/{deviceId}")
    public String deleteDevicedetails(@PathVariable String deviceId){
        return deviceService.deleteDeviveById(deviceId);
    }

    @PutMapping("update/{deviceId}")
    public DeviceResponseDto updateSimulationConfiguration(@PathVariable String deviceId, @RequestBody DeviceRequestDto request) {
        return deviceService.updateDevice(deviceId,request);
    }

}
