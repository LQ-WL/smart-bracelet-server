package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SchoolDTO {
    private Long id;

    @NotBlank(message = "学校名称不能为空")
    @Size(min = 2, max = 100, message = "学校名称长度必须在2-100个字符之间")
    private String name;

    @Size(max = 200, message = "地址长度不能超过200个字符")
    private String address;

    @Size(max = 50, message = "联系人长度不能超过50个字符")
    private String contactPerson;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "联系电话格式不正确")
    private String contactPhone;

    private Boolean enabled = true;
}