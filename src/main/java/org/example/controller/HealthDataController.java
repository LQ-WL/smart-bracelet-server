package org.example.controller;

import jakarta.validation.Valid;
import org.example.dto.ApiResponse;
import org.example.dto.HealthDataDTO;
import org.example.dto.BraceletDataDTO;
import org.example.entity.HealthData;
import org.example.service.HealthDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthDataController {

    private static final Logger log = LoggerFactory.getLogger(HealthDataController.class);

    @Autowired
    private HealthDataService healthDataService;

    @PostMapping("/upload")
    public ApiResponse<HealthData> uploadData(@Valid @RequestBody BraceletDataDTO dataDTO) {
        log.info("接收手环数据, 设备ID: {}, 学号: {}, 心率: {}", 
            dataDTO.getDeviceId(), dataDTO.getStudentId(), dataDTO.getHeartRate());
        HealthData data = healthDataService.processBraceletData(dataDTO);
        log.info("手环数据处理成功, ID: {}", data.getId());
        return ApiResponse.success("数据上传成功", data);
    }

    @GetMapping("/latest/{studentId}")
    public ApiResponse<HealthData> getLatestData(@PathVariable String studentId) {
        log.debug("获取学生最新健康数据, 学号: {}", studentId);
        return healthDataService.getLatestHealthData(studentId)
            .map(data -> ApiResponse.success(data))
            .orElse(ApiResponse.error(404, "未找到健康数据"));
    }

    @GetMapping("/student/{studentId}")
    public ApiResponse<List<HealthData>> getStudentData(@PathVariable String studentId) {
        log.debug("获取学生健康数据列表, 学号: {}", studentId);
        return ApiResponse.success(healthDataService.getStudentHealthData(studentId));
    }

    @GetMapping("/summary/{studentId}")
    public ApiResponse<Map<String, Object>> getStudentSummary(@PathVariable String studentId) {
        log.debug("获取学生健康摘要, 学号: {}", studentId);
        return ApiResponse.success(healthDataService.getStudentHealthSummary(studentId));
    }

    @GetMapping("/page")
    public ApiResponse<List<HealthData>> getDataByPage(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        log.debug("分页获取健康数据, page: {}, size: {}", page, size);
        return ApiResponse.success(healthDataService.getHealthDataByPage(page, size));
    }

    @GetMapping("/student/{studentId}/page")
    public ApiResponse<List<HealthData>> getStudentDataByPage(
            @PathVariable String studentId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        log.debug("分页获取学生健康数据, 学号: {}, page: {}, size: {}", studentId, page, size);
        return ApiResponse.success(healthDataService.getStudentHealthDataByPage(studentId, page, size));
    }
}