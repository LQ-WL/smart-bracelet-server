package org.example.controller;

import jakarta.validation.Valid;
import org.example.dto.ApiResponse;
import org.example.dto.DeviceDTO;
import org.example.entity.Device;
import org.example.service.DeviceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private static final Logger log = LoggerFactory.getLogger(DeviceController.class);

    @Autowired
    private DeviceService deviceService;

    @PostMapping("/register")
    public ApiResponse<Device> registerDevice(@Valid @RequestBody DeviceDTO deviceDTO) {
        log.info("注册设备: {}", deviceDTO.getDeviceId());
        Device device = deviceService.registerDevice(deviceDTO.getDeviceId());
        log.info("设备注册成功, ID: {}", device.getId());
        return ApiResponse.success("设备注册成功", device);
    }

    @PostMapping("/bind")
    public ApiResponse<Device> bindDevice(@RequestParam String deviceId, @RequestParam Long studentId) {
        log.info("绑定设备: {} 到学生: {}", deviceId, studentId);
        Device device = deviceService.bindDeviceToStudent(deviceId, studentId);
        log.info("设备绑定成功, deviceId: {}", deviceId);
        return ApiResponse.success("设备绑定成功", device);
    }

    @PostMapping("/unbind")
    public ApiResponse<Device> unbindDevice(@RequestParam String deviceId) {
        log.info("解绑设备: {}", deviceId);
        Device device = deviceService.unbindDevice(deviceId);
        log.info("设备解绑成功, deviceId: {}", deviceId);
        return ApiResponse.success("设备解绑成功", device);
    }

    @PutMapping("/status")
    public ApiResponse<Device> updateStatus(@RequestParam String deviceId, @RequestParam String status) {
        log.debug("更新设备状态: {}, status: {}", deviceId, status);
        Device device = deviceService.updateDeviceStatus(deviceId, status);
        return ApiResponse.success("状态更新成功", device);
    }

    @PutMapping("/battery")
    public ApiResponse<Device> updateBattery(@RequestParam String deviceId, @RequestParam Integer battery) {
        log.debug("更新设备电量: {}, battery: {}", deviceId, battery);
        Device device = deviceService.updateDeviceBattery(deviceId, battery);
        return ApiResponse.success("电量更新成功", device);
    }

    @GetMapping("/{deviceId}")
    public ApiResponse<Device> getDeviceByDeviceId(@PathVariable String deviceId) {
        log.debug("获取设备: {}", deviceId);
        return deviceService.getDeviceByDeviceId(deviceId)
            .map(device -> ApiResponse.success(device))
            .orElse(ApiResponse.error(404, "设备不存在"));
    }

    @GetMapping("/student/{studentId}")
    public ApiResponse<Device> getDeviceByStudent(@PathVariable Long studentId) {
        log.debug("获取学生设备, studentId: {}", studentId);
        return deviceService.getDeviceByStudentId(studentId)
            .map(device -> ApiResponse.success(device))
            .orElse(ApiResponse.error(404, "该学生未绑定设备"));
    }

    @GetMapping
    public ApiResponse<List<Device>> getAllDevices() {
        log.debug("获取所有设备列表");
        return ApiResponse.success(deviceService.getAllDevices());
    }

    @GetMapping("/bound")
    public ApiResponse<List<Device>> getBoundDevices() {
        log.debug("获取已绑定设备列表");
        return ApiResponse.success(deviceService.getAllBoundDevices());
    }
}