package com.library.seat.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class LoginForm {

    @NotBlank(message = "请输入学号或管理员账号")
    private String studentNo;

    @NotBlank(message = "请输入密码")
    private String password;
}
