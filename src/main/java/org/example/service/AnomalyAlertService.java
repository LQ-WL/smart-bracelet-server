package org.example.service;

import org.example.entity.AnomalyAlert;
import org.example.dto.PageDTO;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AnomalyAlertService {
    AnomalyAlert createAlert(AnomalyAlert alert);
    AnomalyAlert processAlert(Long id, String processedBy, String note);
    void processAlert(Long id);
    void deleteAlert(Long id);
    Optional<AnomalyAlert> getAlertById(Long id);
    List<AnomalyAlert> getAllAlerts();
    List<AnomalyAlert> getUnprocessedAlerts();
    List<AnomalyAlert> getProcessedAlerts();
    List<AnomalyAlert> getAlertsByStudentId(String studentId);
    List<AnomalyAlert> getAlertsByTimeRange(LocalDateTime start, LocalDateTime end);
    List<AnomalyAlert> getAlertsByLevel(String level);
    List<AnomalyAlert> getAlertsByClassName(String className);
    PageDTO<AnomalyAlert> getAlertsByPage(Integer page, Integer size);
    Long countUnprocessedAlerts();
    Long countUnprocessedAlertsByLevel(String level);
    AnomalyAlert checkAndCreateAlert(String studentId, Integer heartRate, Double temperature);
}