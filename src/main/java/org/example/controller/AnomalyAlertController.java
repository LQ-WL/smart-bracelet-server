package org.example.controller;

import org.example.dto.ApiResponse;
import org.example.entity.AnomalyAlert;
import org.example.service.AnomalyAlertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AnomalyAlertController {

    private static final Logger log = LoggerFactory.getLogger(AnomalyAlertController.class);

    @Autowired
    private AnomalyAlertService anomalyAlertService;

    @GetMapping
    public ApiResponse<List<AnomalyAlert>> getAllAlerts() {
        log.debug("获取所有预警列表");
        return ApiResponse.success(anomalyAlertService.getAllAlerts());
    }

    @GetMapping("/unprocessed")
    public ApiResponse<List<AnomalyAlert>> getUnprocessedAlerts() {
        log.debug("获取未处理预警列表");
        return ApiResponse.success(anomalyAlertService.getUnprocessedAlerts());
    }

    @GetMapping("/student/{studentId}")
    public ApiResponse<List<AnomalyAlert>> getStudentAlerts(@PathVariable String studentId) {
        log.debug("获取学生预警列表, 学号: {}", studentId);
        return ApiResponse.success(anomalyAlertService.getAlertsByStudentId(studentId));
    }

    @GetMapping("/{id}")
    public ApiResponse<AnomalyAlert> getAlertById(@PathVariable Long id) {
        log.debug("获取预警详情, ID: {}", id);
        return anomalyAlertService.getAlertById(id)
            .map(alert -> ApiResponse.success(alert))
            .orElse(ApiResponse.error(404, "预警不存在"));
    }

    @PutMapping("/{id}/process")
    public ApiResponse<Void> processAlert(@PathVariable Long id) {
        log.info("处理预警, ID: {}", id);
        anomalyAlertService.processAlert(id);
        log.info("预警处理成功, ID: {}", id);
        return ApiResponse.success("预警处理成功", null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteAlert(@PathVariable Long id) {
        log.info("删除预警, ID: {}", id);
        anomalyAlertService.deleteAlert(id);
        log.info("预警删除成功, ID: {}", id);
        return ApiResponse.success("预警删除成功", null);
    }
}