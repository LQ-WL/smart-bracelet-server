package org.example.service;

import org.example.dto.BraceletDataDTO;
import org.example.dto.HealthDataDTO;
import org.example.entity.HealthData;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface HealthDataService {
    HealthData processBraceletData(BraceletDataDTO data);
    Optional<HealthData> getLatestHealthData(String studentId);
    List<HealthData> getStudentHealthData(String studentId);
    List<HealthData> getRecentHealthData(String studentId, Integer limit);
    Map<String, Object> getStudentHealthSummary(String studentId);
    List<HealthData> getHealthDataByPage(Integer page, Integer size);
    List<HealthData> getStudentHealthDataByPage(String studentId, Integer page, Integer size);
}