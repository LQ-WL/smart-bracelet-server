package org.example.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentHealthSummaryDTO {
    private String studentId;
    private String studentName;
    private String className;
    private Integer todaySteps;
    private Double avgHeartRate;
    private Double avgTemperature;
    private Integer lastHeartRate;
    private Double lastTemperature;
    private String anomalyStatus;
}
