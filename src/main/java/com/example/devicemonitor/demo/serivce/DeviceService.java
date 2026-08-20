package com.example.devicemonitor.demo.service;

import com.example.devicemonitor.demo.dtos.*;
import com.example.devicemonitor.demo.entity.Device;
import com.example.devicemonitor.demo.entity.DeviceConfiguration;
import com.example.devicemonitor.demo.entity.PollingData;
import com.example.devicemonitor.demo.exception.DeviceNotFoundException;
import com.example.devicemonitor.demo.kafka.DeviceConfigurationProducer;
import com.example.devicemonitor.demo.repository.DeviceRepository;
import com.example.devicemonitor.demo.repository.PollingDataRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.aspectj.weaver.tools.cache.SimpleCacheFactory.enabled;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceConfigurationProducer deviceConfigurationProducer;
    private final PollingDataRepository pollingDataRepository;

    private static final Set<ParameterType> REQUIRED_PARAMETRES = Set.of(ParameterType.values());

    public DeviceService(DeviceRepository deviceRepository, DeviceConfigurationProducer deviceConfigurationProducer, PollingDataRepository pollingDataRepository) {
        this.deviceRepository = deviceRepository;
        this.deviceConfigurationProducer = deviceConfigurationProducer;
        this.pollingDataRepository = pollingDataRepository;
    }

    @Transactional
    public DeviceResponseDto create(
            DeviceRequestDto request) {
//        validateRequest(request);
        if (deviceRepository.existsById(
                request.getDeviceId())) {
            throw new DeviceNotFoundException("Device already exists: "
                    + request.getDeviceId());
        }
        Device device = new Device();
        device.setDeviceId(request.getDeviceId());
        applyRequest(device, request);
        Device savedDevice = deviceRepository.save(device);
        DeviceConfigurationEvent event = new DeviceConfigurationEvent();
        event.setDeviceId(device.getDeviceId());
        event.setPollingEnabled(device.isActive());
        event.setDeviceName(device.getDeviceName());
        event.setPollingInterval(device.getPollingInterval());
        event.setEventType( DeviceEventType.CREATED);
        event.setEventId(UUID.randomUUID().toString());
        event.setConfigurationVersion(savedDevice.getVersion());
        event.setConfigurations(
                savedDevice.getConfigurations()
                        .stream()
                        .map(config -> {
                            ParameterConfigurationDto dto = new ParameterConfigurationDto();
                            dto.setParameterType(config.getParameterType().name());
                            dto.setUnit(config.getUnit());
                            dto.setSimulationMinimum(config.getSimulationMinimum());
                            dto.setSimulationMaximum(config.getSimulationMaximum());
                            return dto;
                        })
                        .toList()
        );
        deviceConfigurationProducer.publish(event);
        return toResponse(savedDevice);
    }

    @Transactional
    public DeviceResponseDto updateDevice(String deviceId, DeviceRequestDto request) {
        Device device = deviceRepository.findById(deviceId).orElseThrow(() -> new DeviceNotFoundException("Device not found: " + deviceId));
        updateRequest(device, request);
        Device savedDevice = deviceRepository.save(device);
        DeviceConfigurationEvent event = new DeviceConfigurationEvent();
        event.setDeviceId(savedDevice.getDeviceId());
        event.setPollingEnabled(savedDevice.isActive());
        event.setDeviceName(savedDevice.getDeviceName());
        event.setPollingInterval(savedDevice.getPollingInterval());
        event.setEventType(DeviceEventType.UPDATED);
        event.setEventId(UUID.randomUUID().toString());
        event.setConfigurationVersion(savedDevice.getVersion() + 1);
        event.setConfigurations(
                savedDevice.getConfigurations()
                        .stream()
                        .map(config -> {
                            ParameterConfigurationDto dto = new ParameterConfigurationDto();
                            dto.setParameterType(config.getParameterType().name());
                            dto.setUnit(config.getUnit());
                            dto.setSimulationMinimum(config.getSimulationMinimum());
                            dto.setSimulationMaximum(config.getSimulationMaximum());
                            return dto;
                        })
                        .toList()
        );
        deviceConfigurationProducer.publish(event);
        return toResponse(savedDevice);
    }

    public List<DeviceResponseDto> getAllDevices() {
        return deviceRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<SimulatorDevice> getAllEnabledDevices() {
        List<Device> devices = deviceRepository.findByActiveTrue();
        return devices.stream()
                .map(this::toSimulatorDevice)
                .toList();
    }

    @Transactional
    public void savePollingData(Device device, DeviceTelemetryEvent event) {

        if (event.getConfigurations() == null || event.getConfigurations().isEmpty()) {
            return;
        }
        List<PollingData> pollingDataList = new ArrayList<>();
        for (ParameterValueDto parameter : event.getConfigurations()) {
            PollingData pollingData = new PollingData();
            pollingData.setEventId(event.getEventId());
            pollingData.setParameterType(ParameterType.valueOf(parameter.getParameterType()));
            pollingData.setValue(parameter.getValue());
            pollingData.setUnit(parameter.getUnit());
            pollingData.setRecordedAt(event.getGeneratedAt());
            /*
             * Associates polling data with the
             * existing device.
             */
            pollingData.setDevice(device);
            pollingDataList.add(pollingData);
        }
        pollingDataRepository.saveAll(pollingDataList);
        /*
         * Force insert during this transaction,
         * so duplicate event errors are detected
         * here instead of later.
         */
        pollingDataRepository.flush();

    }

    @Transactional
    public DeviceResponseDto changePollingStatus(String deviceId, boolean enabled) {
        Device device = deviceRepository
                .findById(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found: " + deviceId));
        device.setActive(enabled);
        Device savedDevice = deviceRepository.save(device);
        DeviceConfigurationEvent event = new DeviceConfigurationEvent();
        event.setDeviceId(device.getDeviceId());
        event.setPollingEnabled(device.isActive());
        event.setDeviceName(device.getDeviceName());
        event.setPollingInterval(device.getPollingInterval());
        event.setEventType(enabled ? DeviceEventType.ENABLED : DeviceEventType.DISABLED);
        event.setEventId(UUID.randomUUID().toString());
        event.setConfigurationVersion(savedDevice.getVersion());
        event.setConfigurations(
                savedDevice.getConfigurations()
                        .stream()
                        .map(config -> {
                            ParameterConfigurationDto dto = new ParameterConfigurationDto();
                            dto.setParameterType(config.getParameterType().name());
                            dto.setUnit(config.getUnit());
                            dto.setSimulationMinimum(config.getSimulationMinimum());
                            dto.setSimulationMaximum(config.getSimulationMaximum());
                            return dto;
                        })
                        .toList()
        );
        deviceConfigurationProducer.publish(event);
        return toResponse(savedDevice);
    }

    private void applyRequest(Device device, DeviceRequestDto request) {
        device.setDeviceName(request.getDeviceName());
        device.setLocation(request.getLocation());
        device.setActive(request.isActive());
        device.setPollingInterval(request.getPollingInterval());
        device.setCreatedDate(LocalDate.now().atStartOfDay());
        device.clearConfigurations();
        request.getConfigurations()
                .forEach(configurationDto -> {
                    DeviceConfiguration configuration =
                            new DeviceConfiguration(
                                    configurationDto.getParameterType(),
                                    configurationDto.getUnit(),
                                    configurationDto.getSimulationMinimum(),
                                    configurationDto.getSimulationMaximum());
                    device.addConfiguration(configuration);
                });
    }

    private DeviceResponseDto toResponse(Device device) {
        List<DeviceConfigurationDto>
                configurations =
                device.getConfigurations()
                        .stream()
                        .map(configuration ->
                                new DeviceConfigurationDto(
                                        configuration.getConfigurationId(),
                                        configuration.getParameterType(),
                                        configuration.getUnit(),
                                        configuration.getSimulationMinimum(),
                                        configuration.getSimulationMaximum()))
                        .toList();

        return new DeviceResponseDto(
                device.getDeviceId(),
                device.getDeviceName(),
                device.getLocation(),
                device.isActive(),
                configurations,
                device.getPollingInterval(),
                device.getCreatedDate());
    }

    private void updateConfigurations(Device device, List<DeviceConfigurationDto> requestConfigs) {
        Map<Long, DeviceConfiguration> existingConfigs = device.getConfigurations()
                .stream()
                .collect(Collectors.toMap(
                        DeviceConfiguration::getConfigurationId,
                        Function.identity()));
        List<DeviceConfiguration> updatedConfigs = new ArrayList<>();
        for (DeviceConfigurationDto dto : requestConfigs) {
            DeviceConfiguration config;
            if (dto.getConfigurationId() != null && existingConfigs.containsKey(dto.getConfigurationId())) {
                config = existingConfigs.get(dto.getConfigurationId());
            } else {
                config = new DeviceConfiguration();
                config.setDevice(device);
            }
            config.setParameterType(dto.getParameterType());
            config.setUnit(dto.getUnit());
            config.setSimulationMinimum(dto.getSimulationMinimum());
            config.setSimulationMaximum(dto.getSimulationMaximum());
            updatedConfigs.add(config);
        }
        device.getConfigurations().clear();
        updatedConfigs.forEach(device::addConfiguration);
    }

    private void updateRequest(Device device, DeviceRequestDto request) {
        device.setDeviceName(request.getDeviceName());
        device.setLocation(request.getLocation());
        device.setActive(request.isActive());
        device.setPollingInterval(request.getPollingInterval());
        updateConfigurations(device, request.getConfigurations());
    }

    @Transactional
    public String deleteDeviveById(String deviceId) {
        Device device = deviceRepository
                .findById(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found: " + deviceId));
        deviceRepository.deleteById(device.getDeviceId());
        DeviceConfigurationEvent event = new DeviceConfigurationEvent();
        event.setDeviceId(device.getDeviceId());
        event.setEventType(DeviceEventType.DELETED);
        deviceConfigurationProducer.publish(event);
        return "Device Deleted Successfully";
    }

    private SimulatorDevice toSimulatorDevice(Device device) {
        SimulatorDevice simulatorDevice = new SimulatorDevice();
        simulatorDevice.setDeviceId(device.getDeviceId());
        simulatorDevice.setDeviceName(device.getDeviceName());
        simulatorDevice.setPollingEnabled(device.isActive());
        simulatorDevice.setPollingInterval(device.getPollingInterval());
        simulatorDevice.setConfigurationVersion(device.getVersion());
        simulatorDevice.setConfigurations(device.getConfigurations()
                .stream()
                .map(this::toParameterConfiguration)
                .toList());
        return simulatorDevice;
    }

    private ParameterConfigurationDto toParameterConfiguration(DeviceConfiguration config) {
        ParameterConfigurationDto dto = new ParameterConfigurationDto();
        dto.setParameterType(config.getParameterType().name());
        dto.setUnit(config.getUnit());
        dto.setSimulationMinimum(config.getSimulationMinimum());
        dto.setSimulationMaximum(config.getSimulationMaximum());
        return dto;
    }
}
