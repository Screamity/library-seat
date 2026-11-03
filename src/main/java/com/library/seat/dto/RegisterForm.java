package com.library.seat.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
public class RegisterForm {

    @NotBlank(message = "请输入学号")
    @Pattern(regexp = "^[0-9A-Za-z]{4,20}$", message = "学号需为 4-20 位数字或字母")
    private String studentNo;

    @NotBlank(message = "请输入姓名")
    @Size(min = 2, max = 50, message = "姓名长度为 2-50 个字符")
    private String name;

    @NotBlank(message = "请输入密码")
    @Size(min = 6, max = 32, message = "密码长度为 6-32 位")
    private String password;

    @NotBlank(message = "请再次输入密码")
    private String confirmPassword;
}
