package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class StudentDTO {
    private Long id;

    @NotBlank(message = "学号不能为空")
    @Pattern(regexp = "^[A-Za-z0-9]{4,20}$", message = "学号格式不正确，长度4-20位字母或数字")
    private String studentId;

    @NotBlank(message = "学生姓名不能为空")
    @Size(min = 2, max = 50, message = "学生姓名长度必须在2-50个字符之间")
    private String name;

    @Pattern(regexp = "^男$|^女$", message = "性别只能为男或女")
    private String gender;

    private String birthDate;

    @Size(max = 50, message = "家长姓名长度不能超过50个字符")
    private String parentName;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "家长电话格式不正确")
    private String parentPhone;

    @NotNull(message = "班级ID不能为空")
    private Long classId;

    private Boolean enabled = true;
}