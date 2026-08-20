package com.example.devicemonitor.demo.repository;

import com.example.devicemonitor.demo.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface DeviceRepository extends JpaRepository<Device, String> {
    List<Device> findByActiveTrue();
}
