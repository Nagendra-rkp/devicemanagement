package com.example.devicemonitor.demo.repository;

import com.example.devicemonitor.demo.entity.PollingData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PollingDataRepository extends JpaRepository<PollingData, Long> {
    boolean existsByEventId(String eventId);
}
