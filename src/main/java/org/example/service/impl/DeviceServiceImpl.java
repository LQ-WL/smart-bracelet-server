package org.example.service.impl;

import org.example.entity.Device;
import org.example.entity.Student;
import org.example.repository.DeviceRepository;
import org.example.repository.StudentRepository;
import org.example.service.DeviceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DeviceServiceImpl implements DeviceService {

    private static final Logger log = LoggerFactory.getLogger(DeviceServiceImpl.class);

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Override
    public Device registerDevice(String deviceId) {
        log.debug("注册设备: {}", deviceId);
        if (deviceRepository.findByDeviceId(deviceId).isPresent()) {
            throw new RuntimeException("设备已注册");
        }
        Device device = new Device();
        device.setDeviceId(deviceId);
        device.setStatus("OFFLINE");
        device.setBattery(100);
        return deviceRepository.save(device);
    }

    @Override
    public Device bindDeviceToStudent(String deviceId, Long studentId) {
        log.debug("绑定设备: {} 到学生: {}", deviceId, studentId);
        Device device = deviceRepository.findByDeviceIdWithStudent(deviceId)
            .orElseGet(() -> {
                Device newDevice = new Device();
                newDevice.setDeviceId(deviceId);
                return newDevice;
            });

        if (device.getStudent() != null && !device.getStudent().getId().equals(studentId)) {
            throw new RuntimeException("设备已绑定到其他学生");
        }

        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("学生不存在"));

        Optional<Device> studentDevice = deviceRepository.findByStudentId(studentId);
        if (studentDevice.isPresent()) {
            if (studentDevice.get().getDeviceId().equals(deviceId)) {
                return studentDevice.get();
            }
            throw new RuntimeException("该学生已绑定其他设备");
        }

        device.setStudent(student);
        device.setStatus("ONLINE");
        return deviceRepository.save(device);
    }

    @Override
    public Device unbindDevice(String deviceId) {
        log.debug("解绑设备: {}", deviceId);
        Device device = deviceRepository.findByDeviceIdWithStudent(deviceId)
            .orElseThrow(() -> new RuntimeException("设备不存在"));
        device.setStudent(null);
        device.setStatus("OFFLINE");
        return deviceRepository.save(device);
    }

    @Override
    public Optional<Device> getDeviceByDeviceId(String deviceId) {
        log.debug("获取设备: {}", deviceId);
        return deviceRepository.findByDeviceIdWithStudent(deviceId);
    }

    @Override
    public Optional<Device> getDeviceByStudentId(Long studentId) {
        log.debug("获取学生设备, studentId: {}", studentId);
        return deviceRepository.findByStudentId(studentId);
    }

    @Override
    public Device updateDeviceStatus(String deviceId, String status) {
        log.debug("更新设备状态: {}, status: {}", deviceId, status);
        if (!"ONLINE".equals(status) && !"OFFLINE".equals(status)) {
            throw new IllegalArgumentException("设备状态只能为ONLINE或OFFLINE");
        }
        Device device = deviceRepository.findByDeviceIdWithStudent(deviceId)
            .orElseThrow(() -> new RuntimeException("设备不存在"));
        device.setStatus(status);
        if ("ONLINE".equals(status)) {
            device.setLastOnlineTime(LocalDateTime.now());
        }
        return deviceRepository.save(device);
    }

    @Override
    public Device updateDeviceBattery(String deviceId, Integer battery) {
        log.debug("更新设备电量: {}, battery: {}", deviceId, battery);
        if (battery == null || battery < 0 || battery > 100) {
            throw new IllegalArgumentException("设备电量必须在0-100之间");
        }
        Device device = deviceRepository.findByDeviceIdWithStudent(deviceId)
            .orElseThrow(() -> new RuntimeException("设备不存在"));
        device.setBattery(battery);
        return deviceRepository.save(device);
    }

    @Override
    public Device updateLastOnlineTime(String deviceId) {
        log.debug("更新设备最后在线时间: {}", deviceId);
        Device device = deviceRepository.findByDeviceId(deviceId)
            .orElseThrow(() -> new RuntimeException("设备不存在"));
        device.setLastOnlineTime(LocalDateTime.now());
        device.setStatus("ONLINE");
        return deviceRepository.save(device);
    }

    @Override
    public List<Device> getAllBoundDevices() {
        log.debug("获取所有已绑定设备");
        return deviceRepository.findAllBoundDevices();
    }

    @Override
    public List<Device> getDevicesByClassId(Long classId) {
        log.debug("获取班级设备, classId: {}", classId);
        return deviceRepository.findByClassId(classId);
    }

    @Override
    public List<Device> getAllDevices() {
        log.debug("获取所有设备");
        return deviceRepository.findAllWithStudent();
    }

    @Override
    public void checkAndUpdateOfflineDevices() {
        log.debug("检查离线设备");
        LocalDateTime fiveMinutesAgo = LocalDateTime.now().minusMinutes(5);
        List<Device> devices = deviceRepository.findOfflineDevices(fiveMinutesAgo);
        if (devices.isEmpty()) {
            return;
        }
        for (Device device : devices) {
            device.setStatus("OFFLINE");
            log.info("设备离线: {}", device.getDeviceId());
        }
        deviceRepository.saveAll(devices);
    }
}