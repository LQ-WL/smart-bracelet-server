package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ParentDTO {
    private Long id;

    @NotBlank(message = "家长姓名不能为空")
    @Size(min = 2, max = 50, message = "家长姓名长度必须在2-50个字符之间")
    private String name;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Size(max = 20, message = "关系长度不能超过20个字符")
    private String relation;

    @Size(max = 200, message = "地址长度不能超过200个字符")
    private String address;

    private Boolean enabled = true;
}