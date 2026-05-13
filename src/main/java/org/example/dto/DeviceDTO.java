package org.example.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class DeviceDTO {
    private Long id;

    @NotBlank(message = "设备ID不能为空")
    @Pattern(regexp = "^[A-Za-z0-9]{4,30}$", message = "设备ID格式不正确")
    private String deviceId;

    private Long studentId;

    @Pattern(regexp = "^ONLINE$|^OFFLINE$", message = "状态只能为ONLINE或OFFLINE")
    private String status;

    @Min(value = 0, message = "电量最小值为0")
    @Max(value = 100, message = "电量最大值为100")
    private Integer battery;
}