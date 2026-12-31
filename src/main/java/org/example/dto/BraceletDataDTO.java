package org.example.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BraceletDataDTO {

    @NotBlank(message = "设备ID不能为空")
    @Size(max = 100, message = "设备ID长度不能超过100个字符")
    private String deviceId;

    @NotBlank(message = "学号不能为空")
    @Size(max = 50, message = "学号长度不能超过50个字符")
    private String studentId;

    @Size(max = 50, message = "学生姓名长度不能超过50个字符")
    private String studentName;

    @Min(value = 0, message = "心率不能小于0")
    @Max(value = 300, message = "心率不能大于300")
    private Integer heartRate;

    @DecimalMin(value = "25.0", message = "体温不能低于25°C")
    @DecimalMax(value = "45.0", message = "体温不能高于45°C")
    private Double temperature;

    @Min(value = 0, message = "步数不能小于0")
    private Integer steps;

    @Min(value = 0, message = "电量不能小于0")
    @Max(value = 100, message = "电量不能大于100")
    private Integer battery;

    @Size(max = 100, message = "位置长度不能超过100个字符")
    private String location;

    @Size(max = 30, message = "数据时间格式不正确")
    private String dataTime;
}
