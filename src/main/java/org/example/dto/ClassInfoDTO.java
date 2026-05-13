package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ClassInfoDTO {
    private Long id;

    @NotBlank(message = "班级名称不能为空")
    @Size(min = 2, max = 50, message = "班级名称长度必须在2-50个字符之间")
    private String className;

    @NotBlank(message = "年级不能为空")
    @Size(min = 2, max = 20, message = "年级长度必须在2-20个字符之间")
    private String grade;

    @Size(max = 50, message = "班主任姓名长度不能超过50个字符")
    private String teacherName;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "班主任电话格式不正确")
    private String teacherPhone;

    @NotNull(message = "学校ID不能为空")
    private Long schoolId;

    private Boolean enabled = true;
}