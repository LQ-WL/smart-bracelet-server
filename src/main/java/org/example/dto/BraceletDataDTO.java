package org.example.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BraceletDataDTO {
    private String deviceId;
    private String studentId;
    private String studentName;
    private Integer heartRate;
    private Double temperature;
    private Integer steps;
    private Integer battery;
    private String location;
    private String dataTime;
}