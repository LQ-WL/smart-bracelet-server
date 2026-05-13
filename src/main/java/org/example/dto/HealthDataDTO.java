package org.example.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HealthDataDTO {
    private Long id;

    @NotBlank(message = "设备ID不能为空")
    private String deviceId;

    @NotBlank(message = "学号不能为空")
    private String studentId;

    @NotBlank(message = "学生姓名不能为空")
    private String studentName;

    @NotNull(message = "心率不能为空")
    @Min(value = 0, message = "心率最小值为0")
    @Max(value = 300, message = "心率最大值为300")
    private Integer heartRate;

    @NotNull(message = "体温不能为空")
    @Min(value = 25, message = "体温最小值为25")
    @Max(value = 45, message = "体温最大值为45")
    private Double temperature;

    @NotNull(message = "步数不能为空")
    @Min(value = 0, message = "步数最小值为0")
    private Integer steps;

    @Min(value = 0, message = "电量最小值为0")
    @Max(value = 100, message = "电量最大值为100")
    private Integer battery;

    private String location;

    private String dataTime;
}