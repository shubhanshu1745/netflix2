package com.netflix.user.repository;

import com.netflix.user.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeviceRepository extends JpaRepository<Device, String> {
    List<Device> findByUserIdOrderByLastActiveAtDesc(String userId);
}
