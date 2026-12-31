package org.example.service.impl;

import org.example.dto.BraceletDataDTO;
import org.example.entity.AnomalyAlert;
import org.example.entity.Device;
import org.example.entity.HealthData;
import org.example.entity.Student;
import org.example.repository.AnomalyAlertRepository;
import org.example.repository.DeviceRepository;
import org.example.repository.HealthDataRepository;
import org.example.repository.StudentRepository;
import org.example.service.HealthDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@Transactional
public class HealthDataServiceImpl implements HealthDataService {

    private static final Logger log = LoggerFactory.getLogger(HealthDataServiceImpl.class);

    @Autowired
    private HealthDataRepository healthDataRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private AnomalyAlertRepository anomalyAlertRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Override
    public HealthData processBraceletData(BraceletDataDTO dataDTO) {
        log.debug("处理手环数据, 设备ID: {}, 学号: {}", dataDTO.getDeviceId(), dataDTO.getStudentId());
        Student student = studentRepository.findByStudentId(dataDTO.getStudentId())
            .orElseThrow(() -> new RuntimeException("学生不存在，无法上传健康数据"));

        HealthData healthData = new HealthData();
        healthData.setDeviceId(dataDTO.getDeviceId());
        healthData.setStudentId(dataDTO.getStudentId());
        healthData.setStudentName(student.getName());
        healthData.setHeartRate(dataDTO.getHeartRate());
        healthData.setTemperature(dataDTO.getTemperature());
        healthData.setSteps(dataDTO.getSteps());
        healthData.setBattery(dataDTO.getBattery());
        healthData.setLocation(dataDTO.getLocation());
        healthData.setDataTime(LocalDateTime.now());

        if (dataDTO.getDataTime() != null && !dataDTO.getDataTime().isEmpty()) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                healthData.setDataTime(LocalDateTime.parse(dataDTO.getDataTime(), formatter));
            } catch (Exception e) {
                log.warn("时间解析失败，使用当前时间: {}", dataDTO.getDataTime());
            }
        }

        HealthData saved = healthDataRepository.save(healthData);

        checkAndCreateAnomalyAlerts(saved, student);

        Optional<Device> deviceOpt = deviceRepository.findByDeviceId(dataDTO.getDeviceId());
        if (deviceOpt.isPresent()) {
            Device device = deviceOpt.get();
            if (dataDTO.getBattery() != null) {
                device.setBattery(dataDTO.getBattery());
            }
            device.setLastOnlineTime(LocalDateTime.now());
            device.setStatus("ONLINE");
            deviceRepository.save(device);
        }

        return saved;
    }

    private void checkAndCreateAnomalyAlerts(HealthData healthData, Student student) {
        List<String> anomalies = new ArrayList<>();
        String alertLevel = "LOW";

        if (healthData.getHeartRate() != null) {
            if (healthData.getHeartRate() > 150 || healthData.getHeartRate() < 40) {
                anomalies.add("心率异常: " + healthData.getHeartRate() + " bpm");
                alertLevel = "HIGH";
            } else if (healthData.getHeartRate() > 120 || healthData.getHeartRate() < 50) {
                anomalies.add("心率异常: " + healthData.getHeartRate() + " bpm");
                if (!"HIGH".equals(alertLevel)) {
                    alertLevel = "MEDIUM";
                }
            }
        }

        if (healthData.getTemperature() != null) {
            if (healthData.getTemperature() > 38.0 || healthData.getTemperature() < 35.0) {
                anomalies.add("体温异常: " + healthData.getTemperature() + " °C");
                alertLevel = "HIGH";
            } else if (healthData.getTemperature() > 37.5 || healthData.getTemperature() < 35.5) {
                anomalies.add("体温异常: " + healthData.getTemperature() + " °C");
                if (!"HIGH".equals(alertLevel)) {
                    alertLevel = "MEDIUM";
                }
            }
        }

        if (!anomalies.isEmpty()) {
            AnomalyAlert alert = new AnomalyAlert();
            alert.setStudentId(healthData.getStudentId());
            alert.setStudentName(student.getName());
            if (student.getClassInfo() != null) {
                alert.setClassName(student.getClassInfo().getClassName());
            }
            List<String> alertTypes = new ArrayList<>();
            if (healthData.getHeartRate() != null
                && (healthData.getHeartRate() > 120 || healthData.getHeartRate() < 50)) {
                alertTypes.add("心率异常");
            }
            if (healthData.getTemperature() != null
                && (healthData.getTemperature() > 37.5 || healthData.getTemperature() < 35.5)) {
                alertTypes.add("体温异常");
            }
            alert.setAlertType(String.join(",", alertTypes));
            alert.setAlertMessage(String.join("；", anomalies));
            alert.setAlertLevel(alertLevel);
            alert.setHeartRate(healthData.getHeartRate());
            alert.setTemperature(healthData.getTemperature());
            alert.setSteps(healthData.getSteps());
            alert.setAlertTime(healthData.getDataTime());
            alert.setProcessed(false);
            anomalyAlertRepository.save(alert);
            log.info("创建异常预警, 学号: {}, 类型: {}, 级别: {}", healthData.getStudentId(), alertTypes, alertLevel);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<HealthData> getLatestHealthData(String studentId) {
        log.debug("获取学生最新健康数据, 学号: {}", studentId);
        return healthDataRepository.findFirstByStudentIdOrderByDataTimeDesc(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HealthData> getStudentHealthData(String studentId) {
        log.debug("获取学生健康数据列表, 学号: {}", studentId);
        return healthDataRepository.findByStudentIdOrderByDataTimeDesc(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HealthData> getRecentHealthData(String studentId, Integer limit) {
        int pageSize = limit == null || limit <= 0 ? 50 : Math.min(limit, 500);
        log.debug("获取学生最近健康数据, 学号: {}, 数量: {}", studentId, pageSize);
        return healthDataRepository.findByStudentId(studentId, PageRequest.of(0, pageSize)).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getStudentHealthSummary(String studentId) {
        log.debug("获取学生健康摘要, 学号: {}", studentId);
        Map<String, Object> summary = new HashMap<>();
        Optional<HealthData> latest = healthDataRepository.findFirstByStudentIdOrderByDataTimeDesc(studentId);
        if (latest.isPresent()) {
            HealthData data = latest.get();
            summary.put("latestHeartRate", data.getHeartRate());
            summary.put("latestTemperature", data.getTemperature());
            summary.put("latestSteps", data.getSteps());
            summary.put("latestBattery", data.getBattery());
            summary.put("latestDataTime", data.getDataTime());
            summary.put("location", data.getLocation());
        }
        return summary;
    }

    @Override
    @Transactional(readOnly = true)
    public List<HealthData> getHealthDataByPage(Integer page, Integer size) {
        log.debug("分页获取健康数据, page: {}, size: {}", page, size);
        return healthDataRepository.findAllByOrderByDataTimeDesc(PageRequest.of(page, size)).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HealthData> getStudentHealthDataByPage(String studentId, Integer page, Integer size) {
        log.debug("分页获取学生健康数据, 学号: {}, page: {}, size: {}", studentId, page, size);
        return healthDataRepository.findByStudentId(studentId, PageRequest.of(page, size)).getContent();
    }
}