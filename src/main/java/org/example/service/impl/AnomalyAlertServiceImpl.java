package org.example.service.impl;

import org.example.entity.AnomalyAlert;
import org.example.repository.AnomalyAlertRepository;
import org.example.service.AnomalyAlertService;
import org.example.dto.PageDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AnomalyAlertServiceImpl implements AnomalyAlertService {

    private static final Logger log = LoggerFactory.getLogger(AnomalyAlertServiceImpl.class);

    @Autowired
    private AnomalyAlertRepository anomalyAlertRepository;

    @Override
    public AnomalyAlert createAlert(AnomalyAlert alert) {
        log.debug("创建预警");
        return anomalyAlertRepository.save(alert);
    }

    @Override
    public AnomalyAlert processAlert(Long id, String processedBy, String note) {
        log.debug("处理预警, ID: {}", id);
        AnomalyAlert alert = getAlertById(id)
            .orElseThrow(() -> new RuntimeException("预警不存在"));
        alert.setProcessed(true);
        alert.setProcessedBy(processedBy);
        alert.setProcessedNote(note);
        alert.setProcessedTime(LocalDateTime.now());
        return anomalyAlertRepository.save(alert);
    }

    @Override
    public void processAlert(Long id) {
        log.debug("处理预警, ID: {}", id);
        AnomalyAlert alert = getAlertById(id)
            .orElseThrow(() -> new RuntimeException("预警不存在"));
        alert.setProcessed(true);
        alert.setProcessedTime(LocalDateTime.now());
        anomalyAlertRepository.save(alert);
    }

    @Override
    public void deleteAlert(Long id) {
        log.debug("删除预警, ID: {}", id);
        anomalyAlertRepository.deleteById(id);
    }

    @Override
    public Optional<AnomalyAlert> getAlertById(Long id) {
        log.debug("获取预警, ID: {}", id);
        return anomalyAlertRepository.findById(id);
    }

    @Override
    public List<AnomalyAlert> getAllAlerts() {
        log.debug("获取所有预警");
        return anomalyAlertRepository.findAll();
    }

    @Override
    public List<AnomalyAlert> getUnprocessedAlerts() {
        log.debug("获取未处理预警");
        return anomalyAlertRepository.findByProcessedFalseOrderByAlertTimeDesc();
    }

    @Override
    public List<AnomalyAlert> getProcessedAlerts() {
        log.debug("获取已处理预警");
        return anomalyAlertRepository.findByProcessedTrueOrderByAlertTimeDesc();
    }

    @Override
    public List<AnomalyAlert> getAlertsByStudentId(String studentId) {
        log.debug("获取学生预警, 学号: {}", studentId);
        return anomalyAlertRepository.findByStudentIdOrderByAlertTimeDesc(studentId);
    }

    @Override
    public List<AnomalyAlert> getAlertsByTimeRange(LocalDateTime start, LocalDateTime end) {
        log.debug("获取时间范围内的预警");
        return anomalyAlertRepository.findByTimeRange(start, end);
    }

    @Override
    public List<AnomalyAlert> getAlertsByLevel(String level) {
        log.debug("获取级别的预警, 级别: {}", level);
        return anomalyAlertRepository.findByAlertLevelAndProcessedFalse(level);
    }

    @Override
    public List<AnomalyAlert> getAlertsByClassName(String className) {
        log.debug("获取班级预警, 班级: {}", className);
        return anomalyAlertRepository.findByClassNameAndProcessedFalseOrderByAlertTimeDesc(className);
    }

    @Override
    public PageDTO<AnomalyAlert> getAlertsByPage(Integer page, Integer size) {
        log.debug("分页获取预警, page: {}, size: {}", page, size);
        Page<AnomalyAlert> alertPage = anomalyAlertRepository.findAll(
            PageRequest.of(page, size)
        );
        return new PageDTO<>(
            alertPage.getContent(),
            alertPage.getTotalElements()
        );
    }

    @Override
    public Long countUnprocessedAlerts() {
        log.debug("统计未处理预警数量");
        return anomalyAlertRepository.countUnprocessedAlerts();
    }

    @Override
    public Long countUnprocessedAlertsByLevel(String level) {
        log.debug("统计级别未处理预警数量, 级别: {}", level);
        return anomalyAlertRepository.countUnprocessedAlertsByLevel(level);
    }

    @Override
    public AnomalyAlert checkAndCreateAlert(String studentId, Integer heartRate, Double temperature) {
        log.debug("检查并创建预警, 学号: {}", studentId);
        List<String> anomalyMessages = new ArrayList<>();
        int severity = 0;

        if (heartRate != null) {
            if (heartRate > 150 || heartRate < 40) {
                anomalyMessages.add("心率异常: " + heartRate + " bpm");
                severity = 2;
            } else if (heartRate > 120 || heartRate < 50) {
                anomalyMessages.add("心率异常: " + heartRate + " bpm");
                severity = Math.max(severity, 1);
            }
        }

        if (temperature != null) {
            if (temperature > 38.0 || temperature < 35.0) {
                anomalyMessages.add("体温异常: " + temperature + " °C");
                severity = 2;
            } else if (temperature > 37.5 || temperature < 35.5) {
                anomalyMessages.add("体温异常: " + temperature + " °C");
                severity = Math.max(severity, 1);
            }
        }

        if (!anomalyMessages.isEmpty()) {
            AnomalyAlert alert = new AnomalyAlert();
            alert.setStudentId(studentId);
            alert.setAlertType(buildAlertType(anomalyMessages));
            alert.setAlertLevel(severity == 2 ? "HIGH" : "MEDIUM");
            alert.setAlertMessage(String.join("；", anomalyMessages));
            alert.setHeartRate(heartRate);
            alert.setTemperature(temperature);
            return createAlert(alert);
        }

        return null;
    }

    private String buildAlertType(List<String> anomalyMessages) {
        List<String> types = new ArrayList<>();
        if (anomalyMessages.stream().anyMatch(message -> message.startsWith("心率"))) {
            types.add("心率异常");
        }
        if (anomalyMessages.stream().anyMatch(message -> message.startsWith("体温"))) {
            types.add("体温异常");
        }
        return String.join(",", types);
    }
}