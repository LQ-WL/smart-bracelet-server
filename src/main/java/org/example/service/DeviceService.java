package org.example.service;

import org.example.entity.Device;
import org.example.dto.PageDTO;
import java.util.List;
import java.util.Optional;

public interface DeviceService {
    Device registerDevice(String deviceId);
    Device bindDeviceToStudent(String deviceId, Long studentId);
    Device unbindDevice(String deviceId);
    Optional<Device> getDeviceByDeviceId(String deviceId);
    Optional<Device> getDeviceByStudentId(Long studentId);
    Device updateDeviceStatus(String deviceId, String status);
    Device updateDeviceBattery(String deviceId, Integer battery);
    Device updateLastOnlineTime(String deviceId);
    List<Device> getAllBoundDevices();
    List<Device> getDevicesByClassId(Long classId);
    List<Device> getAllDevices();
    void checkAndUpdateOfflineDevices();
}