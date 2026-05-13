package org.example.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsDTO {
    private Long totalStudents;
    private Long totalDevices;
    private Long onlineDevices;
    private Long offlineDevices;
    private Long totalAnomalies;
    private Long unprocessedAnomalies;
    private Long highRiskAlerts;
    private Long todayAnomalies;
    private Double avgHeartRate;
    private Double avgTemperature;
    private Long totalSteps;
}
